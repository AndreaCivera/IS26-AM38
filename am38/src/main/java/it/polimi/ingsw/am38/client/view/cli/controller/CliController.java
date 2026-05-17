package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.view.cli.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewUpperRow;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.view.cli.rendering.BiddingTrailView;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewPlayer;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;

import java.rmi.RemoteException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class CliController {

    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final CardSelectionResolver cardSelectionResolver;

    private final Map<Class<? extends ParsedCommand>, Consumer<ParsedCommand>> handlers = new HashMap<>();

    public CliController(CliContext cliContext,
                         IConnectionToServer connectionToServer,
                         CardSelectionResolver cardSelectionResolver) {
        this.connectionToServer = connectionToServer;
        this.cliContext = cliContext;
        this.cardSelectionResolver = cardSelectionResolver;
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

            if (cliContext.getState() != CliState.LOBBY) {
                System.err.println("You must select a game before joining");
                return;
            }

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
            try {
                handleShowPlayersInLobby((ShowPlayersInLobbyCommand) cmd);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });

        handlers.put(ReadyCommand.class, cmd -> {
            handleReady((ReadyCommand) cmd);
        });
        handlers.put(AddNewGameParametersControl.class, cmd -> {
             handleAddGameConfiguration((AddNewGameParametersControl) cmd);
        });
        handlers.put(ColorsCommand.class, cmd -> {
            handleColors((ColorsCommand) cmd);
        });

        handlers.put(ReconnectCommand.class, cmd -> {
            handleReconnection((ReconnectCommand) cmd);
        });

        handlers.put(ReconnectLastCommand.class, cmd -> {
            handleReconnectLast();
        });

    }

    private void showHelp() {
        System.out.println("""
                help                                            show this help
                games                                           show available games
                create game <gameName> <numOfPlayers>           create a new game
                select game <gameName>                          select a game to join
                colors                                          show available colors
                join <playerName> <color>                       join a game
                ready                                           mark yourself as read
                players                                         show other players in lobby
                board                                           show board
                player <playerName>                             show a player's tribe
                position <cell>                                 choose a BiddingTrail cell, example: position 1
                pick <upper/lower> <n> [<upper/lower> <n> ...]  pick one or more cards, example: pick upper 2 lower 1
                quit                                            exit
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

        int userPosition = parsedCommand.biddingCellPosition();
        int internalPosition = userPosition - 1;

        if (internalPosition < 0) {
            System.err.println("Position must be at least 1");
            return;
        }

        try {
            connectionToServer.setPosition(internalPosition);
        } catch (RemoteException e) {
            System.out.println("Cannot place your totem");
        }
    }

    private void handlePickCard(PickCardCommand parsedCommand) {
        if (cliContext.getState() != CliState.CHOOSING_CARD) {
            System.err.println("You cannot pick a card");
            return;
        }

        try {
            List<CardDTO> selectedCharacters = new ArrayList<>();
            List<CardDTO> selectedBuildings = new ArrayList<>();
            Set<CardPickInput> alreadyPicked = new HashSet<>();

            for (CardPickInput pick : parsedCommand.picks()) {
                if (!alreadyPicked.add(pick)) {
                    System.err.println("You cannot pick the same card twice");
                    return;
                }

                CardSelection selection = cardSelectionResolver.resolveCardSelection(
                        pick.row(),
                        pick.index()
                );

                selectedCharacters.addAll(selection.selectedCharacters());
                selectedBuildings.addAll(selection.selectedBuildings());
            }

            connectionToServer.chooseCard(selectedCharacters, selectedBuildings);

        } catch (IllegalArgumentException e) {
            System.err.println("Invalid selection: " + e.getMessage());
        } catch (RemoteException e) {
            System.err.println("Cannot choose card: " + e.getMessage());
        }
    }

    private void handleShowGames() {
        cliContext.setState(CliState.WAITING_SERVER);
        try{
            connectionToServer.showGames();
        }
        catch (RemoteException e) {
            System.out.println("Cannot show Games");
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleShowBoard() {
        VirtualGameState state = cliContext.getVirtualGameState();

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

        VirtualGameState state = cliContext.getVirtualGameState();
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
        try {
            cliContext.setGameName(parsedCommand.gameName());
            connectionToServer.selectLobbyGame(parsedCommand.gameName());
        } catch (RemoteException e) {
            System.err.println("Cannot select your game: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleShowPlayersInLobby(ShowPlayersInLobbyCommand parsedCommand) throws RemoteException {
        if (cliContext.getState() != CliState.LOBBY) {
            System.err.println("You cannot see the other players connected");
            return;
        }
        connectionToServer.showPlayersInLobby();
    }

    private void handleReady(ReadyCommand parsedCommand) {
        if (cliContext.getState() != CliState.LOBBY) {
            System.err.println("You cannot set ready");
            return;
        }
        try {
            cliContext.setState(CliState.WAITING_SERVER);
            connectionToServer.readyToPlay();
        } catch (RemoteException e) {
            System.err.println("Cannot read your ready to play" + e.getMessage());
        }
    }

    private void handleAddGameConfiguration(AddNewGameParametersControl parsedCommand) {
        if(cliContext.getState() != CliState.MAIN_MENU){
            System.err.println("You cannot add game");
            return;
        }

        try{
            connectionToServer.addNewGameLobby(parsedCommand.gameParameters());
        }
        catch (RemoteException e){
            System.err.println("Cannot add game: " + e.getMessage());
        }

    }
    private void handleColors(ColorsCommand parsedCommand) {
        Set<ColorType> usedColors = cliContext.getPlayersInLobby()
                .keySet()
                .stream()
                .map(VirtualTotem::getColorType)
                .collect(Collectors.toSet());

        System.out.println("Available colors:");

        for (ColorType color : ColorType.values()) {
            if (!usedColors.contains(color)) {
                System.out.println(color);
            }
        }
    }

    // =======================
// RECONNECTION METHODS
// =======================

    private static final String SESSION_FILE = "sessions.json";

    /**
     * Metodo centrale per effettuare la riconnessione
     */
    private void reconnectWithToken(ConnectionToken token)
            throws RemoteException, ConnectionException {

        if (token == null) {
            System.err.println("Invalid token.");
            return;
        }

        if (token.isExpired()) {
            System.err.println("Session expired. Please login again.");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        cliContext.setGameName(token.getGameId());

        // ✅ il totem NON viene salvato nel contesto
        Totem totem = new Totem(
                token.getPlayerName(),
                token.getColorType(),
                token.getTokenId()
        );

        connectionToServer.reconnect(totem, token.getGameId());

        System.out.println("Reconnecting to game "
                + token.getGameId() + " as "
                + token.getPlayerName());
    }

    private void handleReconnection(ReconnectCommand cmd) {

        try {
            // ✅ pulizia preventiva
            TokenLoader.purgeExpired(SESSION_FILE);

            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            if (tokens.isEmpty()) {
                System.err.println("No saved sessions found.");
                return;
            }

            ConnectionToken selected = tokens.stream()
                    .filter(t ->
                            t.getGameId().equalsIgnoreCase(cmd.gameName()) &&
                                    t.getPlayerName().equalsIgnoreCase(cmd.playerName())
                    )
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                System.err.println("No saved session found for this player/game.");
                return;
            }

            reconnectWithToken(selected);

        } catch (ConnectionException e) {
            System.err.println("Reconnection failed: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);

        } catch (RemoteException e) {
            System.err.println("Network error during reconnection: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleReconnectLast() {

        try {
            TokenLoader.purgeExpired(SESSION_FILE);

            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            if (tokens.isEmpty()) {
                System.err.println("No saved sessions found.");
                return;
            }

            ConnectionToken lastValid = tokens.stream()
                    .filter(t -> !t.isExpired())
                    .reduce((first, second) -> second)
                    .orElse(null);

            if (lastValid == null) {
                System.err.println("No valid (non-expired) sessions found.");
                return;
            }

            reconnectWithToken(lastValid);

        } catch (ConnectionException e) {
            System.err.println("Reconnection failed: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);

        } catch (RemoteException e) {
            System.err.println("Network error during reconnection: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }
}

