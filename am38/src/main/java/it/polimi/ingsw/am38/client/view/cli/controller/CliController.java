package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickInput;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.client.view.cli.input.ParsedCommand;
import it.polimi.ingsw.am38.client.view.cli.input.commands.*;
import it.polimi.ingsw.am38.client.view.cli.rendering.BiddingTrailView;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewBottomRow;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewPlayer;
import it.polimi.ingsw.am38.client.view.cli.rendering.ViewUpperRow;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelection;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardSelectionResolver;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class CliController {

    // File used to store saved reconnection sessions.
    private static final String SESSION_FILE = "session.json";

    private final CliContext cliContext;
    private final IConnectionToServer connectionToServer;
    private final CardSelectionResolver cardSelectionResolver;
    private final CardPickPermissionResolver cardPickPermissionResolver;

    // Maps each parsed command type to its handler.
    private final Map<Class<? extends ParsedCommand>, Consumer<ParsedCommand>> handlers = new HashMap<>();

    public CliController(CliContext cliContext,
                         IConnectionToServer connectionToServer,
                         CardSelectionResolver cardSelectionResolver,
                         CardPickPermissionResolver cardPickPermissionResolver) {
        this.connectionToServer = connectionToServer;
        this.cliContext = cliContext;
        this.cardSelectionResolver = cardSelectionResolver;
        this.cardPickPermissionResolver = cardPickPermissionResolver;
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

    // Keeps command registration type-safe while storing handlers in a common map.
    private <T extends ParsedCommand> void register(Class<T> commandType, Consumer<T> handler) {
        handlers.put(commandType, command -> handler.accept(commandType.cast(command)));
    }

    private void register(Class<? extends ParsedCommand> commandType, Runnable handler) {
        handlers.put(commandType, command -> {
            commandType.cast(command);
            handler.run();
        });
    }

    private void initHandlers() {
        register(InvalidCommand.class, cmd ->
                CLIConsole.error(cmd.reason())
        );

        register(QuitCommand.class, this::handleQuitGame);

        register(HelpCommand.class, this::showHelp);

        register(GamesCommand.class, this::handleShowGames);

        register(JoinCommand.class, c -> {
            if (cliContext.getState() != CliState.LOBBY) {
                CLIConsole.error("You must select a game before joining");
                return;
            }

            connectionToServer.addPlayer(c.color(), c.playerName());
        });

        register(ShowBoardCommand.class, this::handleShowBoard);

        register(ShowPlayerCommand.class, this::handleShowPlayer);

        register(PlaceTotemCommand.class, this::handlePlaceTotem);

        register(PickCardCommand.class, this::handlePickCard);

        register(SelectGameCommand.class, this::handleSelectGame);

        register(ShowPlayersInLobbyCommand.class, this::handleShowPlayersInLobby);

        register(ReadyCommand.class, this::handleReady);

        register(AddNewGameParametersControl.class, this::handleAddGameConfiguration);

        register(ColorsCommand.class, this::handleColors);

        register(ReconnectCommand.class, this::handleReconnection);

        register(ReconnectLastCommand.class, this::handleReconnectLast);

        register(DisconnectCommand.class, this::handleDisconnect);

        register(BackMenuCommand.class, this::handleBackToMenu);

        register(DBScoringCommand.class, this::handleDBScoring);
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

            boolean canPick = cardPickPermissionResolver.hasAnyValidPickAvailable();

            if (canPick && (picks == null || picks.isEmpty())) {
                CLIConsole.error("You must pick at least one valid card.");
                return;
            }

            if (!canPick) {
                if (picks != null && !picks.isEmpty()) {
                    CLIConsole.error("No valid cards available. You must pass.");
                    return;
                }

                CLIConsole.println("No valid cards available. You get nothing.");
                cliContext.setState(CliState.WAITING_SERVER);
                connectionToServer.chooseCard(List.of(), List.of());
                return;
            }

            cardPickPermissionResolver.validatePicks(picks);

            List<CardDTO> selectedCharacters = new ArrayList<>();
            List<CardDTO> selectedBuildings = new ArrayList<>();
            Set<CardPickInput> alreadyPicked = new HashSet<>();

            for (CardPickInput pick : picks) {
                if (!alreadyPicked.add(pick)) {
                    CLIConsole.error("You cannot pick the same card twice");
                    return;
                }

                CardSelection selection = cardSelectionResolver.resolveCardSelection(
                        pick.row(),
                        pick.index()
                );

                selectedCharacters.addAll(selection.selectedCharacters());
                selectedBuildings.addAll(selection.selectedBuildings());
            }

            cliContext.setState(CliState.WAITING_SERVER);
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
        BiddingTrailView.print(state.getBiddingTrail());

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

        if (state == null) {
            CLIConsole.error("Game state not available yet");
            return;
        }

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

        CLIConsole.println("Waiting for server reconnection... "
                + "You will be reconnected during the position selection phase "
                + "as the last player.");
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

            if (tokens.isEmpty()) {
                CLIConsole.error("No saved sessions found.");
                return;
            }

            ConnectionToken lastValid = tokens.getLast();

            reconnectWithToken(lastValid);

        } catch (ConnectionException e) {
            CLIConsole.error("Reconnection failed: " + e.getMessage());
            cliContext.setState(CliState.MAIN_MENU);
        }
    }

    private void handleDisconnect() {
        if (cliContext.getState() == CliState.LOBBY || cliContext.getState() == CliState.MAIN_MENU) {
            CLIConsole.error("You cannot disconnect from the game");
            return;
        }

        connectionToServer.disconnectFromPlay();
    }

    private void handleQuitGame() {
        if (cliContext.getState() == CliState.MAIN_MENU) {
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

        if (dbScoringCommand.numOfPlayer() < 2 ||
                dbScoringCommand.numOfPlayer() > 5) {
            CLIConsole.error("No valid number of player given.");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.showLeaderBoard(dbScoringCommand.numOfPlayer());
    }

    private void handleBackToMenu() {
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
                connectionToServer.disconnectFromPlay();
            }

            case LOBBY, START_GAME -> {
                cliContext.setState(CliState.WAITING_SERVER);
                connectionToServer.disconnectFromPlay();

                cliContext.refreshContext();
            }

            default -> CLIConsole.error("You cannot go back to menu now.");
        }
    }
}