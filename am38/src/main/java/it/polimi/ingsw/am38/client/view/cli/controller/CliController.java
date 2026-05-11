package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.output.CliOutPrinter;
import it.polimi.ingsw.am38.client.view.cli.output.CliServerResponseHandler;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewUpperRow;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.client.view.cli.rendering.BiddingTrailView;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewPlayer;
import it.polimi.ingsw.am38.network.servermessage.errortype.ErrorType;

import java.rmi.RemoteException;
import java.util.*;
import java.util.function.Consumer;

public class CliController {

    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final CardSelectionResolver cardSelectionResolver;
    private final ClientStateView clientStateView;
    private final CliOutPrinter cliOutPrinter;

    private final Map<Class<? extends ParsedCommand>, Consumer<ParsedCommand>> handlers = new HashMap<>();

    public CliController(CliContext cliContext,
                         IConnectionToServer connectionToServer,
                         CardSelectionResolver cardSelectionResolver,
                         ClientStateView clientStateview,
                         CliOutPrinter cliOutPrinter) {
        this.connectionToServer = connectionToServer;
        this.cliContext = cliContext;
        this.cardSelectionResolver = cardSelectionResolver;
        this.clientStateView = clientStateview;
        this.cliOutPrinter = cliOutPrinter;
        initHandlers();
    }

    public void handleCommand(ParsedCommand parsedCommand) {
        Consumer<ParsedCommand> handler = handlers.get(parsedCommand.getClass());

        if (handler != null) {
            handler.accept(parsedCommand);
        } else {
            System.err.println("Unknown command type: " + parsedCommand.getClass().getSimpleName());
        }
    }

    private void initHandlers() {

        handlers.put(InvalidCommand.class, cmd -> {
            InvalidCommand c = (InvalidCommand) cmd;
            System.err.println(c.reason());
        });

        handlers.put(QuitCommand.class, cmd -> {
            cliContext.stop();
            System.out.println("Exiting CLI");
        });

        handlers.put(HelpCommand.class, cmd -> showHelp());

        handlers.put(GamesCommand.class, cmd -> handleShowGames());

        handlers.put(JoinCommand.class, cmd -> {
            JoinCommand c = (JoinCommand) cmd;

            try {
                connectionToServer.addPlayer(c.color(), c.playerName());
            } catch (RemoteException e) {
                System.err.println("Errore RMI " + e.getMessage());
            }
        });

        handlers.put(ShowBoardCommand.class, cmd -> handleShowBoard());

        handlers.put(ShowPlayerCommand.class, cmd -> {
            handleShowPlayer((ShowPlayerCommand) cmd);
        });

        handlers.put(PlaceTotemCommand.class, cmd -> {
            handlePlaceTotem((PlaceTotemCommand) cmd);
        });

        handlers.put(PickCardCommand.class, cmd -> {
            handlePickCard((PickCardCommand) cmd);
        });

        handlers.put(SelectGameCommand.class, cmd -> {
            handleSelectGame((SelectGameCommand) cmd);
        });

        handlers.put(ShowPlayersInLobbyCommand.class, cmd -> {
            handleShowPlayersInLobby((ShowPlayersInLobbyCommand) cmd);
        });

        handlers.put(ReadyCommand.class, cmd -> {
            handleReady((ReadyCommand) cmd);
        });
    }

    private void showHelp() {
        System.out.println("""
                help                                    show this help
                games                                   show available games
                select game <gameName>                  select a game to join
                join <gameName> <playerName> <color>    join a game
                ready                                   mark yourself as read
                players                                 show other players in lobby
                board                                   show board
                player <playerName>                     show a player's tribe
                position <cell>                         choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <n>                  pick a card, example: pick upper 2
                quit                                    exit
                """);
    }

    private void handlePlaceTotem(PlaceTotemCommand parsedCommand) {
        if (cliContext.getTotem() == null) {
            System.err.println("Totem is not set yet");
            return;
        }
        if (cliContext.getState() != CliState.CHOOSING_POSITION) {
            System.err.println("You cannot place your totem now");
            return;
        }
        try {
            connectionToServer.setPosition(parsedCommand.biddingCellPosition());
        } catch (RemoteException e) {
            System.out.println("Cannot place your totem");
        }
    }

    private void handlePickCard(PickCardCommand parsedCommand) {
        CardSelection selection = cardSelectionResolver.resolveCardSelection(
                parsedCommand.row(),
                parsedCommand.index()
        );
        try{
            connectionToServer.chooseCard(selection.selectedCharacters(),selection.selectedBuildings());
        } catch (RemoteException e) {
            System.out.println("Cannot choose card" + e.getMessage());
        }

    }

    private void handleShowGames() {
        List<GameParameters> games = cliContext.getGameParameters();

        if (games.isEmpty()) {
            System.out.println("No Games found");
            return;
        }

        System.out.println("Available games:");
        for (GameParameters game : games) {
            System.out.println(" - " + game.gameName() +
                    " (" + game.numberOfPlayers() + " players)");
        }
    }

    private void handleShowBoard() {
        VirtualGameState state = clientStateView.getVirtualGameState();

        if (state == null) {
            System.err.println("Board not available yet");
            return;
        }
        if (state.getCardOnBoard() == null || state.getBiddingTrail() == null) {
            System.err.println("Board is incomplete");
            return;
        }

        System.out.println("BIDDING TRAIL:");
        new BiddingTrailView().print(state.getBiddingTrail());

        System.out.println("UPPER ROW:");
        ViewUpperRow.print(state.getCardOnBoard());

        System.out.println("BOTTOM ROW:");
        ViewBottomRow.print(state.getCardOnBoard());
    }

    private void handleShowPlayer(ShowPlayerCommand parsedCommand) {
        if (cliContext.getTotem() == null) {
            System.err.println("Totem is not set yet");
            return;
        }
        if (cliContext.getState() == CliState.MAIN_MENU || cliContext.getState() == CliState.LOBBY) {
            System.err.println("Tribe not available yet");
            return;
        }
        VirtualGameState state = clientStateView.getVirtualGameState();
        if (state == null || state.getPlayerHands() == null) {
            System.err.println("Tribe not available yet");
            return;
        }
        VirtualPlayerHand playerHand = state.getPlayerHands()
                .stream()
                .filter(p -> p.getTotem().getPlayerName().equalsIgnoreCase(parsedCommand.playerName()))
                .findFirst()
                .orElse(null);

        if (playerHand == null) {
            System.err.println("Player not found: " + parsedCommand.playerName());
            return;
        }

        new ViewPlayer().print(playerHand);
    }

    private void handleSelectGame(SelectGameCommand parsedCommand) {

        List<String> gameNames = cliContext.getGameParameters()
                .stream()
                .map(GameParameters::gameName)
                .toList();

        if (cliContext.getState() != CliState.MAIN_MENU) {
            System.err.println("You cannot select your game");
            return;
        }

        // Optional: validate that the selected game exists
        if (!gameNames.contains(parsedCommand.gameName())) {
            System.err.println("Game not found in available list");
            return;
        }

        try {
            connectionToServer.selectLobbyGame(parsedCommand.gameName());
        } catch (RemoteException e) {
            System.err.println("Cannot select your game: " + e.getMessage());
        }
    }

    private void handleShowPlayersInLobby(ShowPlayersInLobbyCommand parsedCommand) {
        if (cliContext.getTotem() == null) {
            System.err.println("Totem is not set yet");
            return;
        }
        if (cliContext.getState() != CliState.LOBBY) {
            System.err.println("You cannot see the other players connected");
            return;
        }
        cliOutPrinter.onConnectionToLobby(clientStateView.getVirtualGameState().getTotems());
    }
    private void handleReady(ReadyCommand parsedCommand) {
        try {
            connectionToServer.readyToPlay();
        } catch (RemoteException e) {
            System.err.println("Cannot read your ready to play" + e.getMessage());
        }
    }

    private void handleAddGameConfiguration(AddNewGameParametersControl parsedCommand) {
        if(cliContext.getState() != CliState.MAIN_MENU){
            System.err.println("You cannot add game");
        }

        try{
            connectionToServer.addNewGameLobby(parsedCommand.getGameParameters());
        }
        catch (RemoteException e){
            System.err.println("Cannot add game: " + e.getMessage());
        }

    }
}

// Vecchia classe
/*
package it.polimi.ingsw.am38.client.cli.controller;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.ClientStateView;
import it.polimi.ingsw.am38.client.cli.CliContext;
import it.polimi.ingsw.am38.client.cli.CliState;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.cli.input.commands.*;
        import it.polimi.ingsw.am38.client.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.client.cli.rendering.ViewUpperRow;
import it.polimi.ingsw.am38.client.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.client.cli.rendering.BiddingTrailView;
import it.polimi.ingsw.am38.client.cli.rendering.ViewPlayer;

import java.rmi.RemoteException;
import java.util.List;

public class CliController {
    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final CardSelectionResolver cardSelectionResolver;
    private final ClientStateView clientStateView;

    public CliController(CliContext cliContext,
                         IConnectionToServer connectionToServer,
                         CardSelectionResolver cardSelectionResolver,
                         ClientStateView clientStateview) {
        this.connectionToServer =  connectionToServer;
        this.cliContext = cliContext;
        this.cardSelectionResolver = cardSelectionResolver;
        this.clientStateView = clientStateview;
    }
    public void handleCommand(ParsedCommand parsedCommand) {
        if(parsedCommand instanceof InvalidCommand invalidCommand){
            System.err.println(invalidCommand.reason());
            return;
        }
        if(parsedCommand instanceof QuitCommand){
            cliContext.stop();
            System.out.println("Exiting CLI");
            return;
        }
        if(parsedCommand instanceof HelpCommand){
            showHelp();
            return;
        }
        if(parsedCommand instanceof GamesCommand){
            handleShowGames();
            return;
        }
        if(parsedCommand instanceof JoinCommand joinCommand){
            Totem totem = new Totem(joinCommand.playerName(),joinCommand.color());
            try{
                connectionToServer.addPlayer(totem.getColor(), totem.getPlayerName());
            } catch(RemoteException e){
                System.err.println("Errore RMI" + e.getMessage());
            }

            cliContext.setTotem(totem);
            return;
        }
        if(parsedCommand instanceof ShowBoardCommand){
            handleShowBoard();
            return;
        }
        if(parsedCommand instanceof ShowPlayerCommand showPlayerCommand){
            handleShowPlayer(showPlayerCommand);
            return;
        }
        if(parsedCommand instanceof PlaceTotemCommand placeTotemCommand){
            handlePlaceTotem(placeTotemCommand);
            return;
        }
        if(parsedCommand instanceof PickCardCommand pickCardCommand){
            handlePickCard(pickCardCommand);
        }
        if(parsedCommand instanceof SelectGameCommand selectGameCommand){
            handleSelectGame(selectGameCommand);
        }
    }

    private void showHelp(){
        System.out.println("""
                help                                    show this help
                games                                   show available games
                select game <gameName>                  select a game to join
                join <gameName> <playerName> <color>    join a game
                board                                   show board
                me                                      show your tribe
                position <cell>                         choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <n>                  pick a card, example: pick upper 2
                quit                                    exit
                exit
                """);
    }

    private void handlePlaceTotem(PlaceTotemCommand parsedCommand){
        if(cliContext.getTotem()==null){
            System.err.println("Totem is not set yet");
            return;
        }
        if(cliContext.getState()!=CliState.CHOOSING_POSITION){
            System.err.println("You cannot place your totem now");
            return;
        }
        try{
            connectionToServer.setPosition(parsedCommand.biddingCellPosition());
        } catch(RemoteException e){
            System.out.println("Cannot place your totem");
        }
    }
    private void handlePickCard(PickCardCommand parsedCommand){
        /*if(cliContext.getTotem()==null){
            System.err.println("Totem is not set yet");
            return;
        }
        if(cliContext.getState()!=CliState.CHOOSING_CARD){
            System.err.println("You cannot pick cards now");
            return;
        }
        System.out.println("Pick command parsed: " + parsedCommand.row() + " " + parsedCommand.index());
        VirtualCardOnBoard virtualCardOnBoard = virtualGameState.getCardOnBoard();

        if(virtualCardOnBoard==null){
            System.err.println("Board is not set yet");
        }

        List<CardId> cardIds;

        if(parsedCommand.row() == CardRow.UPPER){
            cardIds = virtualCardOnBoard.getVirtualUpperRow().getCharacters();
            cardIds = virtualCardOnBoard.getVirtualUpperRow().getBuildings();
        } else{
            cardIds = virtualCardOnBoard.getVirtualBottomRow().getCharacters();
            cardIds = virtualCardOnBoard.getVirtualBottomRow().getBuildings();
        }
        int index = parsedCommand.index();
        if(index<1 || index>cardIds.size()){
            System.err.println("Invalid index");
            return;
        }
        CardId selectedCards = cardIds.get(index-1);

        connectionToServer.chooseCard(
                List.of(selectedCards),
                        cliContext.getTotem()
        );

        CardSelection selection = cardSelectionResolver.resolveCardSelection(
                parsedCommand.row(),
                parsedCommand.index()
        );

    }

    private void handleShowGames(){
        List<GameParameters> games = cliContext.getGameParameters();

        if(games.isEmpty()){
            System.out.println("No Games found");
            return;
        }
        System.out.println("Available games: ");
        for(GameParameters game : games){
            System.out.println(" - " + game.gameName() +
                    " ( " + game.numberOfPlayers() + "players)");
        }
    }

    private void handleShowBoard(){
        VirtualGameState state = clientStateView.getVirtualGameState();

        if(state==null){
            System.err.println("Board not available yet");
            return;
        }
        if(state.getCardOnBoard() == null || state.getBiddingTrail() == null){
            System.err.println("Board is incomplete");
            return;
        }
        System.out.println("BIDDING TRAIL:");
        new BiddingTrailView().print(state.getBiddingTrail());

        System.out.println("UPPER ROW:");
        ViewUpperRow.print(state.getCardOnBoard());

        System.out.println("BOTTOM ROW:");
        ViewBottomRow.print(state.getCardOnBoard());
    }
    public void handleShowPlayer(ShowPlayerCommand parsedCommand){
        if(cliContext.getTotem()==null){
            System.err.println("Totem is not set yet");
        }
        if(cliContext.getState()==CliState.MAIN_MENU || cliContext.getState()==CliState.LOBBY){
            System.err.println("Tribe not available yet");
            return;
        }
        VirtualGameState state = clientStateView.getVirtualGameState();

        VirtualPlayerHand playerHand = state.getPlayerHands().get(cliContext.getTotem().getPlayerName());
        new ViewPlayer().print(playerHand);
    }
    public void handleSelectGame(SelectGameCommand parsedCommand){
        if(cliContext.getState()!=CliState.MAIN_MENU){
            System.err.println("You cannot select your game");
        }
        try{
            connectionToServer.selectLobbyGame(parsedCommand.gameName());
        } catch (RemoteException e) {
            System.err.println("Cannot select your game" + e.getMessage());
        }
    }
}


 */

