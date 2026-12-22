package it.polimi.ingsw.am38.client.view.cli.controller;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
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
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Controls the command-line interface by handling parsed commands and
 * forwarding the corresponding requests to the server connection layer.
 * <p>
 * This class keeps the CLI behavior centralized: it registers command handlers,
 * validates the current CLI state when needed, updates the {@link CliContext},
 * and invokes rendering utilities for local views.
 * </p>
 */
public class CliController {

    /**
     * Resolves the configured session file path used to load saved reconnection tokens.
     */
    private static String sessionFile() {
        return TokenLoader.resolveSessionFilePath();
    }

    /**
     * CLI context containing the current CLI state and shared session data.
     */
    private final CliContext cliContext;

    /**
     * Connection interface used to send commands and requests to the server.
     */
    private final IConnectionToServer connectionToServer;

    /**
     * Resolver used to convert user card selections into selected card DTOs.
     */
    private final CardSelectionResolver cardSelectionResolver;

    /**
     * Resolver used to check and validate whether card picks are allowed.
     */
    private final CardPickPermissionResolver cardPickPermissionResolver;

    /**
     * Map associating each parsed command type with its corresponding handler.
     */
    private final Map<Class<? extends ParsedCommand>, Consumer<ParsedCommand>> handlers = new HashMap<>();

    /**
     * Creates a new CLI controller.
     *
     * @param cliContext the CLI context used to store state and session data
     * @param connectionToServer the connection used to communicate with the server
     * @param cardSelectionResolver the resolver used to resolve selected cards
     * @param cardPickPermissionResolver the resolver used to validate card picking permissions
     */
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

    /**
     * Handles a parsed command by invoking the registered handler for its type.
     * <p>
     * If no handler is registered for the command type, an error message is printed.
     * </p>
     *
     * @param parsedCommand the parsed command to handle
     */
    public void handleCommand(ParsedCommand parsedCommand) {
        Consumer<ParsedCommand> handler = handlers.get(parsedCommand.getClass());

        if (handler != null) {
            handler.accept(parsedCommand);
        } else {
            CLIConsole.error("Unknown command type: " + parsedCommand.getClass().getSimpleName());
        }
    }

    /**
     * Registers a handler for a command type in a type-safe way.
     *
     * @param commandType the command class to register
     * @param handler the handler associated with the command type
     * @param <T> the concrete parsed command type
     */
    private <T extends ParsedCommand> void register(Class<T> commandType, Consumer<T> handler) {
        handlers.put(commandType, command -> handler.accept(commandType.cast(command)));
    }

    /**
     * Registers a handler for a command type that does not require access to
     * the command instance.
     *
     * @param commandType the command class to register
     * @param handler the runnable handler associated with the command type
     */
    private void register(Class<? extends ParsedCommand> commandType, Runnable handler) {
        handlers.put(commandType, command -> {
            commandType.cast(command);
            handler.run();
        });
    }

    /**
     * Initializes all command handlers supported by the CLI controller.
     */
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

    /**
     * Prints the list of commands supported by the CLI.
     */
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
            pick                                      take nothing, if no cards are available
            pick <upper/lower> <n>                    pick a card
            scoring <numOfPlayers>                    show database leaderboard filtered by number of players
            quit                                      exit current game
            reconnect                                 reconnect to last saved game
            reconnect <gameName> <playerName>         reconnect to a specific saved game
            disconnect                                disconnect from game and return to lobby
            """);
    }

    /**
     * Handles the command used to place the player's totem on the bidding trail.
     *
     * @param cmd the command containing the selected bidding cell position
     */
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

    /**
     * Handles the command used to pick one or more cards from the board.
     * <p>
     * The method validates the current CLI state, checks whether card picking is
     * possible, validates the selected picks, resolves them into character and
     * building cards, and sends the final selection to the server.
     * </p>
     *
     * @param cmd the command containing the requested card picks
     */
    private void handlePickCard(PickCardCommand cmd) {
        if (!(cliContext.getState() == CliState.CHOOSING_CARD
                || cliContext.getState() == CliState.EXTRA_CARD_TURN)) {
            CLIConsole.error("You cannot pick a card");
            return;
        }

        try {
            List<CardPickInput> picks = cmd.picks();

            if (picks == null) {
                picks = List.of();
            }

            if (cliContext.getState() == CliState.EXTRA_CARD_TURN) {
                handleExtraCardPick(picks);
                return;
            }

            boolean canPick = cardPickPermissionResolver.hasAnyValidPickAvailable();

            if (!canPick) {
                if (!picks.isEmpty()) {
                    CLIConsole.error("No valid cards available. Use 'pick' without arguments to get nothing.");
                    return;
                }

                CLIConsole.println("No valid cards available. You get nothing.");
                cliContext.setState(CliState.WAITING_SERVER);
                connectionToServer.chooseCard(List.of(), List.of());
                return;
            }

            if (picks.isEmpty()) {
                CLIConsole.error("You must pick at least one valid card.");
                return;
            }

            cardPickPermissionResolver.validatePicks(picks);

            List<CardDTO> selectedCharacters = new ArrayList<>();
            List<CardDTO> selectedBuildings = new ArrayList<>();

            for (CardPickInput pick : picks) {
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

    /**
     * Handles card selection during an extra card turn.
     * <p>
     * The method checks whether an extra-card pick is available, validates the
     * selected pick when present, resolves it into card DTOs, marks the current
     * player as the extra-turn player, and sends the selection to the server.
     * </p>
     *
     * @param picks the card picks requested by the player
     */
    private void handleExtraCardPick(List<CardPickInput> picks) {
        boolean canPick = cardPickPermissionResolver.hasAnyValidExtraCardPickAvailable();

        if (canPick && (picks == null || picks.isEmpty())) {
            markCurrentPlayerAsExtraTurnPlayer();
            cliContext.setState(CliState.WAITING_SERVER);
            connectionToServer.chooseCard(List.of(), List.of());
            return;
        }

        if (!canPick) {
            if (picks != null && !picks.isEmpty()) {
                CLIConsole.error("No valid cards available in the upper row. You must pass.");
                return;
            }

            CLIConsole.println("No valid cards available in the upper row. You get nothing.");
            markCurrentPlayerAsExtraTurnPlayer();
            cliContext.setState(CliState.WAITING_SERVER);
            connectionToServer.chooseCard(List.of(), List.of());
            return;
        }

        cardPickPermissionResolver.validateExtraCardPick(picks);

        CardPickInput pick = picks.getFirst();

        CardSelection selection = cardSelectionResolver.resolveCardSelection(
                pick.row(),
                pick.index()
        );

        List<CardDTO> selectedCharacters = new ArrayList<>(selection.selectedCharacters());
        List<CardDTO> selectedBuildings = new ArrayList<>(selection.selectedBuildings());

        markCurrentPlayerAsExtraTurnPlayer();
        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.chooseCard(selectedCharacters, selectedBuildings);
    }

    /**
     * Marks the current player as the player performing an extra card turn.
     * <p>
     * If an extra-turn player is already stored, or if the current game state,
     * player hands, or totem are not available, the method returns without
     * changing the context.
     * </p>
     */
    private void markCurrentPlayerAsExtraTurnPlayer() {
        if (cliContext.getExtraTurnPlayer() != null) {
            return;
        }

        VirtualGameState gameState = cliContext.getVirtualGameState();

        if (gameState == null || gameState.getPlayerHands() == null || cliContext.getTotem() == null) {
            return;
        }

        VirtualTotem currentPlayerTotem = gameState.getPlayerHands()
                .stream()
                .map(VirtualPlayerHand::getTotem)
                .filter(virtualTotem -> virtualTotem.compare(cliContext.getTotem()))
                .findFirst()
                .orElse(null);

        cliContext.setExtraTurnPlayer(currentPlayerTotem);
    }

    /**
     * Requests the list of available games from the server.
     */
    private void handleShowGames() {
        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.showGames();
    }

    /**
     * Prints the current board, including the bidding trail, upper row and
     * bottom row.
     */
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

    /**
     * Prints the tribe of a selected player.
     *
     * @param cmd the command containing the player name to display
     */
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

    /**
     * Handles the command used to select a game lobby.
     *
     * @param cmd the command containing the selected game name
     */
    private void handleSelectGame(SelectGameCommand cmd) {
        cliContext.setGameName(cmd.gameName());
        connectionToServer.selectLobbyGame(cmd.gameName());
    }

    /**
     * Requests the list of players currently present in the selected lobby.
     */
    private void handleShowPlayersInLobby() {
        if (cliContext.getState() != CliState.LOBBY) {
            CLIConsole.error("You cannot see the other players connected");
            return;
        }

        connectionToServer.showPlayersInLobby();
    }

    /**
     * Marks the current player as ready to start the game.
     */
    private void handleReady() {
        if (cliContext.getState() != CliState.LOBBY) {
            CLIConsole.error("You cannot set ready");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.readyToPlay();
    }

    /**
     * Handles the command used to create a new game lobby.
     *
     * @param cmd the command containing the new game configuration
     */
    private void handleAddGameConfiguration(AddNewGameParametersControl cmd) {
        if (cliContext.getState() != CliState.MAIN_MENU) {
            CLIConsole.error("You cannot add game");
            return;
        }

        connectionToServer.addNewGameLobby(cmd.gameParameters());
    }

    /**
     * Prints the list of available player colors.
     */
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

    /**
     * Reconnects to a game using a saved connection token.
     *
     * @param token the saved connection token to use for reconnection
     */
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

    /**
     * Handles reconnection to a specific saved session.
     *
     * @param cmd the command containing the game name and player name to reconnect with
     */
    private void handleReconnection(ReconnectCommand cmd) {
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(sessionFile());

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

    /**
     * Handles reconnection to the most recently saved session.
     */
    private void handleReconnectLast() {
        try {
            List<ConnectionToken> tokens = TokenLoader.loadTokens(sessionFile());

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

    /**
     * Disconnects the player from the current game when allowed.
     */
    private void handleDisconnect() {
        if (cliContext.getState() == CliState.LOBBY || cliContext.getState() == CliState.MAIN_MENU) {
            CLIConsole.error("You cannot disconnect from the game");
            return;
        }

        connectionToServer.disconnectFromPlay();
    }

    /**
     * Quits the current game when the player is inside a game session.
     */
    private void handleQuitGame() {
        if (cliContext.getState() == CliState.MAIN_MENU) {
            CLIConsole.error("You cannot quit the game, because you are not in one yet");
            return;
        }

        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.disconnectFromPlay();
    }

    /**
     * Handles the database scoring command.
     * <p>
     * The leaderboard can be requested only from the main menu or after the game
     * is over, and only for a valid number of players.
     * </p>
     *
     * @param dbScoringCommand the command containing the requested number of players
     */
    private void handleDBScoring(DBScoringCommand dbScoringCommand) {
        CliState currentState = cliContext.getState();
        if (currentState != CliState.MAIN_MENU &&
                currentState != CliState.GAME_OVER) {
            CLIConsole.error("You cannot request database scoring when you are in game.");
            return;
        }

        if (dbScoringCommand.numOfPlayer() < 2 ||
                dbScoringCommand.numOfPlayer() > 5) {
            CLIConsole.error("No valid number of player given.");
            return;
        }

        cliContext.setReturnState(currentState);
        cliContext.setState(CliState.WAITING_SERVER);
        connectionToServer.showLeaderBoard(dbScoringCommand.numOfPlayer());
    }

    /**
     * Handles the command used to return to the main menu when the current CLI
     * state allows it.
     */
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