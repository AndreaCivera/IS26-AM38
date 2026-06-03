package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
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
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.view.cli.rendering.BiddingTrailView;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewPlayer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;

import java.util.*;
import java.util.function.Consumer;

public class CliController {

    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final CardSelectionResolver cardSelectionResolver;

    private final Map<Class<? extends ParsedCommand>, Consumer<ParsedCommand>> handlers = new HashMap<>();

    private static final String SESSION_FILE = "session.json";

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
            CLIConsole.error("Unknown command type: " + parsedCommand.getClass().getSimpleName());
        }
    }

    private void initHandlers() {

        handlers.put(InvalidCommand.class, cmd ->
                CLIConsole.error(((InvalidCommand) cmd).reason())
        );

        handlers.put(QuitCommand.class, cmd -> handleQuitGame((QuitCommand) cmd));

        handlers.put(HelpCommand.class, cmd -> showHelp());

        handlers.put(GamesCommand.class, cmd -> handleShowGames());

        handlers.put(JoinCommand.class, cmd -> {
            JoinCommand c = (JoinCommand) cmd;

            if (cliContext.getState() != CliState.LOBBY) {
                CLIConsole.error("You must select a game before joining");
                return;
            }

            connectionToServer.addPlayer(c.color(), c.playerName());
        });

        handlers.put(ShowBoardCommand.class, cmd -> handleShowBoard());

        handlers.put(ShowPlayerCommand.class, cmd -> handleShowPlayer((ShowPlayerCommand) cmd));

        handlers.put(PlaceTotemCommand.class, cmd -> handlePlaceTotem((PlaceTotemCommand) cmd));

        handlers.put(PickCardCommand.class, cmd -> handlePickCard((PickCardCommand) cmd));

        handlers.put(SelectGameCommand.class, cmd -> handleSelectGame((SelectGameCommand) cmd));

        handlers.put(ShowPlayersInLobbyCommand.class, cmd -> handleShowPlayersInLobby());

        handlers.put(ReadyCommand.class, cmd -> handleReady());

        handlers.put(AddNewGameParametersControl.class, cmd -> handleAddGameConfiguration((AddNewGameParametersControl) cmd));

        handlers.put(ColorsCommand.class, cmd -> handleColors());

        handlers.put(ReconnectCommand.class, cmd -> handleReconnection((ReconnectCommand) cmd));

        handlers.put(ReconnectLastCommand.class, cmd -> handleReconnectLast());

        handlers.put(DisconnectCommand.class, cmd -> handleDisconnect());

        handlers.put(BackMenuCommand.class, cmd -> {handleBackToMenu((BackMenuCommand) cmd);});

        handlers.put(DBScoringCommand.class, cmd -> handleDBScoring((DBScoringCommand) cmd));
    }

    private void showHelp() {
        CLIConsole.println("""
            help                                      show this help
            games                                     show available games
            create game <gameName> <numOfPlayers>     create a new game
            select game <gameName>                    select a game to join
            colors                                    show available colors
            join <playerName> <color>                 join a game
            ready                                     mark yourself as ready
            players                                   show other players in lobby
            board                                     show board
            player <playerName>                       show a player's tribe
            position <cell>                           choose a BiddingTrail cell
            pick <upper/lower> <n>                    pick a card
            scoring <numOfPlayers>                    show database leaderboard filtered by number of players
            menu                                      return to main menu when allowed
            quit                                      exit current game
            reconnect                                 reconnect to last saved game
            reconnect <gameName> <playerName>         reconnect to a specific saved game
            disconnect                                disconnect from game and return to lobby
            """);
    }

    private void handlePlaceTotem(PlaceTotemCommand cmd) {
        if (cliContext.getTotem() == null) {
            CLIConsole.error("Totem is not set yet");
            return;
        }

        if (cliContext.getState() != CliState.CHOOSING_POSITION) {
            CLIConsole.error("You cannot place your totem now");
            return;
        }

        connectionToServer.setPosition(cmd.biddingCellPosition());
    }

    private void handlePickCard(PickCardCommand cmd) {

        if (cliContext.getState() != CliState.CHOOSING_CARD) {
            CLIConsole.error("You cannot pick a card");
            return;
        }

        try {
            List<CardPickInput> picks = cmd.picks();
            boolean canPick = cardSelectionResolver.hasAnySelectableCard();

            if (canPick && (picks == null || picks.isEmpty())) {
                CLIConsole.error("You must pick at least one valid card.");
                return;
            }

            if (!canPick && picks != null && !picks.isEmpty()) {
                CLIConsole.error("No valid cards available. You must pass.");
                return;
            }

            List<CardDTO> selectedCharacters = new ArrayList<>();
            List<CardDTO> selectedBuildings = new ArrayList<>();
            Set<CardPickInput> alreadyPicked = new HashSet<>();

            if (picks != null) {
                for (CardPickInput pick : picks) {

                    if (!alreadyPicked.add(pick)) {
                        CLIConsole.error("You cannot pick the same card twice");
                        return;
                    }

                    CardSelection selection = cardSelectionResolver.resolveCardSelection(pick.row(), pick.index());

                    selectedCharacters.addAll(selection.selectedCharacters());
                    selectedBuildings.addAll(selection.selectedBuildings());
                }
            }

            connectionToServer.chooseCard(selectedCharacters, selectedBuildings);

        } catch (IllegalArgumentException | IllegalStateException e) {
            CLIConsole.error("Invalid selection: " + e.getMessage());
        }
    }

    private void handleShowGames() {
        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.showGames();
    }

    private void handleShowBoard() {
        VirtualGameState state = cliContext.getVirtualGameState();

        if (state == null) {
            CLIConsole.error("Board not available yet");
            return;
        }

        CLIConsole.println("BIDDING TRAIL:");
        new BiddingTrailView().print(state.getBiddingTrail());

        CLIConsole.println("UPPER ROW:");
        ViewUpperRow.print(state.getCardOnBoard());

        CLIConsole.println("BOTTOM ROW:");
        ViewBottomRow.print(state.getCardOnBoard());
    }

    private void handleShowPlayer(ShowPlayerCommand cmd) {
        if (cliContext.getTotem() == null) {
            CLIConsole.error("Totem is not set yet");
            return;
        }

        VirtualGameState state = cliContext.getVirtualGameState();

        VirtualPlayerHand playerHand = state.getPlayerHands()
                .stream()
                .filter(p -> p.getTotem().getPlayerName().equalsIgnoreCase(cmd.playerName()))
                .findFirst()
                .orElse(null);

        if (playerHand == null) {
            CLIConsole.error("Player not found: " + cmd.playerName());
            return;
        }

        new ViewPlayer().print(playerHand);
    }

    private void handleSelectGame(SelectGameCommand cmd) {
        cliContext.setGameName(cmd.gameName());
        connectionToServer.selectLobbyGame(cmd.gameName());
    }

    private void handleShowPlayersInLobby() {
        if (cliContext.getState() != CliState.LOBBY) {
            CLIConsole.error("You cannot see the other players connected");
            return;
        }

        connectionToServer.showPlayersInLobby();
    }

    private void handleReady() {
        if (cliContext.getState() != CliState.LOBBY) {
            CLIConsole.error("You cannot set ready");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.readyToPlay();
    }

    private void handleAddGameConfiguration(AddNewGameParametersControl cmd) {
        if (cliContext.getState() != CliState.MAIN_MENU) {
            CLIConsole.error("You cannot add game");
            return;
        }

        connectionToServer.addNewGameLobby(cmd.gameParameters());
    }

    private void handleColors() {
        CLIConsole.println("""
            Available colors:
            YELLOW
            ORANGE
            CYAN
            WHITE
            BLACK
            """);
    }

    private void reconnectWithToken(ConnectionToken token) {
        cliContext.setState(CliState.WAITING_SERVER);
        cliContext.setGameName(token.getGameId());

        Totem totem = new Totem(
                token.getPlayerName(),
                token.getColorType(),
                token.getTokenId()
        );

        connectionToServer.reconnect(totem, token.getGameId());

        CLIConsole.println("Reconnecting to game "
                + token.getGameId() + " as "
                + token.getPlayerName());

        CLIConsole.println("In attesa della riconnessione del server... "
                + "Verrai riconnesso durante la fase di set position "
                + "come ultimo giocatore.");
    }

    private void handleReconnection(ReconnectCommand cmd) {

        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken selected = tokens.stream()
                    .filter(t ->
                            t.getGameId().equalsIgnoreCase(cmd.gameName()) &&
                                    t.getPlayerName().equalsIgnoreCase(cmd.playerName())
                    )
                    .findFirst()
                    .orElse(null);

            if (selected == null) {
                CLIConsole.error("No saved session found.");
                return;
            }

            reconnectWithToken(selected);

        } catch (ConnectionException e) {
            CLIConsole.error("Reconnection failed: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleReconnectLast() {
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(SESSION_FILE);

            ConnectionToken lastValid = tokens.stream()
                    .reduce((a, b) -> b)
                    .orElse(null);

            if (lastValid == null) {
                CLIConsole.error("No saved sessions found.");
                return;
            }

            reconnectWithToken(lastValid);

        } catch (ConnectionException e) {
            CLIConsole.error("Reconnection failed: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleDisconnect(){
        if(cliContext.getState()==CliState.LOBBY || cliContext.getState()==CliState.MAIN_MENU){
            CLIConsole.error("You cannot disconnect from the game");
        }
        connectionToServer.disconnectFromPlay();
    }

    private void handleQuitGame(QuitCommand cmd) {
        if(cliContext.getState() == CliState.MAIN_MENU){
            CLIConsole.error("You cannot quit the game, because you are not in one yet");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.disconnectFromPlay();
    }

    private void handleDBScoring(DBScoringCommand dbScoringCommand) {
        if (cliContext.getState() != CliState.MAIN_MENU &&
                cliContext.getState() != CliState.GAME_OVER) {
            CLIConsole.error("You cannot request database scoring when you are in game.");
            return;
        }

        if (dbScoringCommand.getNumOfPlayer() < 2 ||
                dbScoringCommand.getNumOfPlayer() > 5) {
            CLIConsole.error("No valid number of player given.");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.showLeaderBoard(dbScoringCommand.getNumOfPlayer());
    }

    private void handleBackToMenu(BackMenuCommand cmd) {
        switch (cliContext.getState()) {

            case GAME_OVER -> {
                cliContext.setState(CliState.WAITING_SERVER);

                if (cliContext.getVirtualGameState() == null) {
                    CLIConsole.error("Game state not available.");
                    return;
                }

                connectionToServer.showLeaderBoard(
                        cliContext.getVirtualGameState().getPlayerHands().size()
                );

                cliContext.refreshContext();
            }

            case LOBBY, START_GAME -> {
                cliContext.setState(CliState.WAITING_SERVER);
                connectionToServer.disconnectFromPlay();

                cliContext.refreshContext();
            }

            default -> {
                CLIConsole.error("You cannot go back to menu now.");
            }
        }
    }
}