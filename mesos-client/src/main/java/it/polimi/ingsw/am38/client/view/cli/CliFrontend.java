package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.gamestate.TurnType;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.client.network.api.*;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.view.cli.context.CliState;
import it.polimi.ingsw.am38.client.view.cli.output.CliPrinter;
import it.polimi.ingsw.am38.client.view.cli.resolver.CardPickPermissionResolver;

import java.util.*;

/**
 * CLI implementation of {@link ClientFrontend}.
 * <p>
 * This class receives updates from the client networking layer, updates the
 * current {@link CliContext}, delegates output rendering to {@link CliPrinter},
 * and manages CLI state transitions during lobby, turn, reconnection,
 * disconnection and game phases.
 * </p>
 */
public class CliFrontend implements ClientFrontend {

    /**
     * CLI context containing the current state, session data and virtual game state.
     */
    private final CliContext cliContext;

    /**
     * Printer used to display server updates and game events in the CLI.
     */
    private final CliPrinter outPrinter;

    /**
     * Connection used to send automatic requests to the server when needed.
     */
    private  IConnectionToServer connectionToServer;

    /**
     * Resolver used to determine whether the current player has valid card picks available.
     */
    private final CardPickPermissionResolver cardPickPermissionResolver;

    /**
     * Creates a new CLI frontend.
     *
     * @param cliContext the CLI context used to manage state and session data
     * @param outPrinter the printer used to display messages in the CLI
     * @param cardPickPermissionResolver the resolver used to check card picking permissions
     * @throws IllegalArgumentException if any argument is {@code null}
     */
    public CliFrontend(
            CliContext cliContext,
            CliPrinter outPrinter,
            CardPickPermissionResolver cardPickPermissionResolver
    ) {
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }

        if (outPrinter == null) {
            throw new IllegalArgumentException("outPrinter cannot be null");
        }

        if (cardPickPermissionResolver == null) {
            throw new IllegalArgumentException("cardPickPermissionResolver cannot be null");
        }

        this.cliContext = cliContext;
        this.outPrinter = outPrinter;
        this.cardPickPermissionResolver = cardPickPermissionResolver;
    }

    /**
     * Handles the start of a game.
     * <p>
     * The method stores the received game state, prints the initial turn order
     * and sets the CLI state depending on whether the current player must choose
     * the first position.
     * </p>
     *
     * @param gameState the initial virtual game state
     */
    @Override
    public void onStartGame(VirtualGameState gameState) {
        cliContext.setVirtualGameState(gameState);

        outPrinter.onStartGame(gameState);

        List<VirtualTotem> order = gameState.getTotemInOrder();

        if (order == null || order.isEmpty()) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        printTurnOrder(order);

        VirtualTotem firstTotem = order.getFirst();

        if (firstTotem.compare(cliContext.getTotem())) {
            CLIConsole.println("\nYou are the first player. Choose your starting position.");
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            CLIConsole.println("\nWaiting for other players to choose their position.");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    /**
     * Handles a totem position update.
     * <p>
     * The method prints the chosen position, determines the next player, and
     * updates the CLI state either for position choice, card choice, or waiting.
     * </p>
     *
     * @param totem the totem that has been placed
     * @param position the selected bidding trail position
     */
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        outPrinter.onSetPosition(totem, position);

        VirtualGameState gameState = cliContext.getVirtualGameState();
        List<VirtualTotem> order = gameState.getTotemInOrder();

        if (order != null && !order.isEmpty()) {
            VirtualTotem current = order.getFirst();

            CLIConsole.println("\nNext turn: " + current.getPlayerName());

            if (current.compare(cliContext.getTotem())) {
                CLIConsole.println("\nChoose your starting position.");
                cliContext.setState(CliState.CHOOSING_POSITION);
            } else {
                CLIConsole.println("\nAnother player is taking their turn...");
                cliContext.setState(CliState.WAITING_TURN);
            }

            return;
        }

        CLIConsole.println("\nAll players have placed their totems. Now it's time to choose cards...");

        cliContext.setState(CliState.WAITING_SERVER_CHOOSE_CARD_ORDER);
    }

    /**
     * Handles the end of a round.
     * <p>
     * The method updates the CLI state according to the next turn and delegates
     * the round summary printing to the CLI printer.
     * </p>
     *
     * @param roundNumber the number of the round that ended
     */
    @Override
    public void onRoundEnded(Integer roundNumber) {
        if (
                cliContext
                        .getVirtualGameState()
                        .getPlayerTurnOrder()
                        .getFirst()
                        .compareTotem(cliContext.getTotem())
        ) {
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else if (roundNumber == 10) {
            cliContext.setState(CliState.WAITING_SERVER);
        } else {
            cliContext.setState(CliState.WAITING_TURN);
        }

        outPrinter.onRoundEnded(
                cliContext.getVirtualGameState(),
                roundNumber
        );
    }

    /**
     * Handles the end of the game.
     *
     * @param roundNumber the final round number
     * @param scoringResults the final scoring results
     */
    @Override
    public void onEndGame(
            Integer roundNumber,
            ScoringResultsDTO scoringResults
    ) {
        cliContext.setReturnState(CliState.GAME_OVER);
        cliContext.setState(CliState.WAITING_SERVER);
        outPrinter.onEndGame(scoringResults);
        connectionToServer.showLeaderBoard(scoringResults.playerPointDTOS().size());
    }

    /**
     * Handles a card choice update.
     * <p>
     * The method prints the chosen cards, checks the next player in the turn
     * order and either starts the local card choice phase or waits for another
     * player.
     * </p>
     *
     * @param totem the totem of the player who chose cards
     * @param cards the selected card identifiers
     * @param newFoodPoints the updated food points of the player
     * @param newPrestigePoints the updated prestige points of the player
     */
    @Override
    public void onChooseCard(
            VirtualTotem totem,
            List<CardId> cards,
            Integer newFoodPoints,
            Integer newPrestigePoints
    ) {
        VirtualPlayerHand playerHand = cliContext
                .getVirtualGameState()
                .getPlayerHands()
                .stream()
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No player hand found for totem: " + totem
                ));

        Integer deltaFood =
                playerHand.getVirtualScoringTable().getFoodPoints().getValue()
                        - newFoodPoints;

        Integer deltaPrestige =
                playerHand.getVirtualScoringTable().getPrestigePoints().getValue()
                        - newPrestigePoints;

        VirtualGameState gameState = cliContext.getVirtualGameState();

        outPrinter.onChooseCard(totem, cards, deltaFood, deltaPrestige);

        rememberNextExtraTurnPlayer();

        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        if (order != null && !order.isEmpty()) {
            VirtualPlayerTurn current = order.getFirst();

            if (current.getPlayerTotem().compare(cliContext.getTotem())) {
                startCardChoiceOrAutoPass("\nIt's your turn to choose a card.", current.getTurnType());
            } else {
                cliContext.setState(CliState.WAITING_TURN);
                CLIConsole.println("\nWait for your turn.");
            }

            return;
        }

        cliContext.setExtraTurnPlayer(null);
        cliContext.setState(CliState.WAITING_TURN);

        CLIConsole.println(
                "\nAll players have chosen their cards. Waiting for the end of the round."
        );
    }

    /**
     * Remembers the next player who must perform an extra card turn.
     * <p>
     * If the next turn in the current player order is not an extra turn, the
     * stored extra-turn player is cleared.
     * </p>
     */
    private void rememberNextExtraTurnPlayer() {
        VirtualGameState gameState = cliContext.getVirtualGameState();

        if (gameState == null
                || gameState.getPlayerTurnOrder() == null
                || gameState.getPlayerTurnOrder().isEmpty()) {
            cliContext.setExtraTurnPlayer(null);
            return;
        }

        VirtualPlayerTurn nextTurn = gameState.getPlayerTurnOrder().getFirst();

        if (nextTurn != null && nextTurn.getTurnType() == TurnType.EXTRA) {
            cliContext.setExtraTurnPlayer(nextTurn.getPlayerTotem());
        } else {
            cliContext.setExtraTurnPlayer(null);
        }
    }

    /**
     * Handles the application of an event card effect.
     *
     * @param events the event effects applied to players
     * @param cardId the identifier of the event card
     */
    @Override
    public void onEventApplied(
            List<EventEffect> events,
            CardId cardId
    ) {
        outPrinter.onEventApplied(events, cardId);
    }

    /**
     * Handles game exceptions received from the server.
     * <p>
     * The CLI state is restored according to the specific error type so the user
     * can retry the appropriate action when possible.
     * </p>
     *
     * @param gameException the game exception received from the server
     */
    @Override
    public void onGameException(GameException gameException) {
        switch (gameException.getErrorType()) {
            case NO_ACTION_ALLOWED ->
                    outPrinter.onGameException(gameException);

            case NO_CURRENT_PLAYER -> {
                outPrinter.onGameException(gameException);
                cliContext.setState(CliState.WAITING_TURN);
            }

            case NO_VALID_POSITION -> {
                outPrinter.onGameException(gameException);
                cliContext.setState(CliState.CHOOSING_POSITION);
            }

            case NO_VALID_DRAWN_CARD, NOT_ENOUGH_FOOD_FOR_BUILDING -> {
                if (isCurrentlyExtraCardTurn()) {
                    outPrinter.onGameException(gameException);
                    cliContext.setState(CliState.EXTRA_CARD_TURN);
                } else {
                    outPrinter.onGameException(gameException);
                    cliContext.setState(CliState.CHOOSING_CARD);
                }
            }
        }
    }

    /**
     * Checks whether the current turn is an extra card turn.
     *
     * @return {@code true} if the current turn is an extra card turn;
     *         {@code false} otherwise
     */
    private boolean isCurrentlyExtraCardTurn() {
        VirtualGameState gameState = cliContext.getVirtualGameState();

        if (gameState == null || gameState.getPlayerTurnOrder() == null || gameState.getPlayerTurnOrder().isEmpty()) {
            return false;
        }

        VirtualPlayerTurn currentTurn = gameState.getPlayerTurnOrder().get(0);

        return currentTurn.getTurnType() == TurnType.EXTRA;
    }


    /**
     * Handles the list of available game lobbies.
     *
     * @param gameParameters the available game lobby parameters
     */
    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        outPrinter.onShowLobby(gameParameters);
        cliContext.setState(CliState.MAIN_MENU);
    }

    /**
     * Handles notification of a new player connected to the lobby.
     *
     * @param totem the totem of the connected player
     */
    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        cliContext.setState(CliState.LOBBY);
        outPrinter.onNewPlayerConnected(totem);
    }

    /**
     * Handles successful acceptance of the current player into a lobby or game.
     *
     * @param totem the totem assigned to the current player
     */
    @Override
    public void onAcceptedConnection(Totem totem) {
        cliContext.setTotem(totem);
        cliContext.setState(CliState.LOBBY);
        outPrinter.onAcceptedInGame(totem);
    }

    /**
     * Handles a player state update inside the lobby.
     *
     * @param playerState the new player state
     * @param totem the totem of the player whose state changed
     */
    @Override
    public void onNewPlayerState(
            PlayerState playerState,
            VirtualTotem totem
    ) {
        cliContext.setState(CliState.LOBBY);

        switch (playerState) {
            case READY_TO_PLAY ->
                    outPrinter.onReadyToPlay(totem);

            case DISCONNECTED ->
                    outPrinter.onPlayerDisconnected(totem);

            default ->
                    throw new IllegalStateException(
                            "Unexpected value: " + playerState
                    );
        }
    }

    /**
     * Handles a socket connection error.
     */
    @Override
    public void onSocketConnectionError() {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onConnectionServerFailed();
    }

    /**
     * Handles an RMI connection error.
     */
    @Override
    public void onRmiConnectionError() {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onConnectionServerFailed();
    }

    /**
     * Handles a connection error received from the server.
     *
     * @param errorType the type of connection error
     */
    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        switch (errorType) {
            case PLAYER_ALREADY_CONNECTED,
                 PLAYER_PARAMETERS_ALREADY_CHOSEN,
                 PLAYER_NOT_IN_GAME ->

                    cliContext.setState(CliState.LOBBY);

            case LOBBY_FULL,
                 PLAYER_REQUEST_FAILED_SERVER_SIDE,
                 RECONNECTION_FAILED,
                 GAME_LOBBY_NOT_FOUND,
                 GAME_ALREADY_STARTED,
                 LOBBY_ALREADY_EXISTS,
                 INVALID_LOBBY_PARAMETERS ->

                    cliContext.setState(CliState.MAIN_MENU);

            case DB_CONNECTION_FAILURE,
                 QUIT_INVALID ->

                    cliContext.restoreReturnState(CliState.MAIN_MENU);
        }

        outPrinter.onConnectionException(errorType);
    }

    /**
     * Handles the list of players currently present in the lobby.
     *
     * @param playerInLobby map associating each player totem with its lobby state
     */
    @Override
    public void onShowPlayerInLobby(
            Map<VirtualTotem, PlayerState> playerInLobby
    ) {
        cliContext.setState(CliState.LOBBY);
        outPrinter.onConnectionToLobby(playerInLobby);
    }

    /**
     * Handles database leaderboard results.
     *
     * @param scoringResults the database scoring entries
     */
    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        if (cliContext.getState() == CliState.WAITING_SERVER) {
            cliContext.restoreReturnState(CliState.MAIN_MENU);
        }
        outPrinter.onDatabaseScoring(scoringResults);
    }

    /**
     * Handles a player disconnection during lobby or game phases.
     * <p>
     * If the disconnection changes the current turn, the CLI state is updated
     * so that the current player can act when it becomes their turn.
     * </p>
     *
     * @param totem the totem of the disconnected player
     * @param gamePhase the game phase during which the disconnection happened
     */
    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {
        if (gamePhase == GamePhase.IN_LOBBY) {
            outPrinter.onPlayerDisconnected(totem);
            return;
        }

        VirtualGameState gameState = cliContext.getVirtualGameState();
        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        outPrinter.onPlayerDisconnected(totem);

        if (order == null || order.isEmpty()) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        VirtualPlayerTurn current = order.getFirst();

        if (current.getPlayerTotem().compare(cliContext.getTotem())) {
            if (gamePhase == GamePhase.POSITION) {
                CLIConsole.println("\nIt's now your turn to choose position.");
                cliContext.setState(CliState.CHOOSING_POSITION);
            } else {
                startCardChoiceOrAutoPass("\nIt's now your turn to choose a card.", current.getTurnType());
            }
        } else {
            CLIConsole.println("\nWaiting for next player...");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    /**
     * Handles a player reconnection notification.
     *
     * @param totem the totem of the reconnected player
     */
    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        outPrinter.onPlayerReconnected(totem);
    }

    /**
     * Handles reset after the current client is disconnected from the game.
     */
    @Override
    public void onResetAfterDisconnection() {
        cliContext.setState(CliState.MAIN_MENU);
        outPrinter.onResetAfterDisconnection();
    }

    /**
     * Handles acceptance of a reconnection request.
     * <p>
     * The method restores the current player's totem, stores the received game
     * state and updates the CLI state according to the current turn order.
     * </p>
     *
     * @param reconnectedTotem the totem assigned to the reconnected player
     * @param gameState the restored virtual game state
     */
    @Override
    public void onPlayerReconnectionAccepted(
            Totem reconnectedTotem,
            VirtualGameState gameState
    ) {
        if (reconnectedTotem == null || gameState == null) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        cliContext.setTotem(reconnectedTotem);
        cliContext.setVirtualGameState(gameState);

        outPrinter.onPlayerReconnected(
                DTOVirtualMapper.convertTo(new TotemDTO(reconnectedTotem))
        );

        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();;

        if (order == null || order.isEmpty()) {
            CLIConsole.println("\nReconnection accepted.");
            CLIConsole.println("Waiting for the game to continue.");

            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        printTurnOrder(gameState.getTotemInOrder());

        VirtualPlayerTurn currentTotem = order.getFirst();

        if (currentTotem.getPlayerTotem().compare(cliContext.getTotem())) {
            CLIConsole.println(
                    "\nReconnection accepted. It's your turn: choose your position."
            );
            cliContext.setState(CliState.CHOOSING_POSITION);
        } else {
            CLIConsole.println(
                    "\nReconnection accepted. Waiting for other players to choose their position."
            );

            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    /**
     * Handles the waiting state after a reconnection request.
     */
    @Override
    public void onReconnectionWaiting() {
        cliContext.setState(CliState.WAITING_SERVER);
        outPrinter.onReconnectionWaiting();
    }

    /**
     * Handles a new player turn order received from the server.
     * <p>
     * The method stores the extra-turn player when needed and updates the CLI
     * state depending on whether the current player is the first in the order.
     * </p>
     *
     * @param playerOrder the new player turn order
     */
    @Override
    public void onNewPlayerOrder(List<VirtualPlayerTurn> playerOrder) {
        rememberExtraTurnPlayer(playerOrder);

        if (playerOrder == null || playerOrder.isEmpty()) {
            cliContext.setState(CliState.WAITING_TURN);
            return;
        }

        VirtualPlayerTurn first = playerOrder.getFirst();

        if (Objects.equals(cliContext.getState(), CliState.WAITING_SERVER_CHOOSE_CARD_ORDER)) {

            CLIConsole.println("\nFirst player choosing cards: " + first.getPlayerTotem().getPlayerName());

            if (first.compareTotem(cliContext.getTotem())) {
                startCardChoiceOrAutoPass(null, first.getTurnType());
            } else {
                CLIConsole.println("\nWait for your turn to choose cards.");
                cliContext.setState(CliState.WAITING_TURN);
            }

            return;
        }

        if (first.compareTotem(cliContext.getTotem())) {
            startCardChoiceOrAutoPass(null, first.getTurnType());
        } else {
            CLIConsole.println("\nWait for your turn to choose cards.");
            cliContext.setState(CliState.WAITING_TURN);
        }
    }

    /**
     * Remembers the player who must perform an extra card turn.
     * <p>
     * If the first turn in the given order is not an extra turn, the stored
     * extra-turn player is cleared.
     * </p>
     *
     * @param playerOrder the player turn order to inspect
     */
    private void rememberExtraTurnPlayer(List<VirtualPlayerTurn> playerOrder) {
        if (playerOrder == null || playerOrder.isEmpty()) {
            cliContext.setExtraTurnPlayer(null);
            return;
        }

        VirtualPlayerTurn first = playerOrder.getFirst();

        if (first != null && first.getTurnType() == TurnType.EXTRA) {
            cliContext.setExtraTurnPlayer(first.getPlayerTotem());
        } else {
            cliContext.setExtraTurnPlayer(null);
        }
    }

    /**
     * Starts the card choosing phase or automatically passes when no valid card
     * can be selected.
     *
     * @param message the message to print before enabling card choice
     * @param turnType the type of turn to start
     */
    private void startCardChoiceOrAutoPass(String message, TurnType turnType) {
        boolean isExtraCardTurn = turnType == TurnType.EXTRA;

        if (!isExtraCardTurn && !cardPickPermissionResolver.isCurrentPlayerOnBiddingTrail()) {
            cliContext.setState(CliState.WAITING_TURN);
            CLIConsole.println("\nWait for your turn.");
            return;
        }

        if (message != null && !message.isBlank()) {
            CLIConsole.println(message);
        }

        if (isExtraCardTurn) {
            cliContext.setState(CliState.EXTRA_CARD_TURN);

            if (cardPickPermissionResolver.hasAnyValidExtraCardPickAvailable()) {
                CLIConsole.println("Choose one card from the upper row, or type 'pick' to take nothing.");
            } else {
                CLIConsole.println("No selectable cards available. Type 'pick' to take nothing.");
            }

            return;
        }

        cliContext.setState(CliState.CHOOSING_CARD);

        if (cardPickPermissionResolver.hasAnyValidPickAvailable()) {
            CLIConsole.println("Choose a card.");
        } else {
            CLIConsole.println("No selectable cards available. Type 'pick' to take nothing.");
        }
    }

    /**
     * Returns the totem of the player whose turn is currently active.
     *
     * @return the current turn totem, or {@code null} if no current turn is available
     */
    private VirtualTotem getCurrentTurnTotem() {
        VirtualGameState gameState = cliContext.getVirtualGameState();

        if (gameState == null
                || gameState.getPlayerTurnOrder() == null
                || gameState.getPlayerTurnOrder().isEmpty()) {
            return null;
        }

        VirtualPlayerTurn currentTurn = gameState.getPlayerTurnOrder().getFirst();

        return currentTurn == null ? null : currentTurn.getPlayerTotem();
    }

    /**
     * Prints the current turn order in the CLI.
     *
     * @param order the ordered list of virtual totems representing turn order
     */
    private void printTurnOrder(List<VirtualTotem> order) {
        CLIConsole.println("\nTurn order:");

        for (int i = 0; i < order.size(); i++) {
            VirtualTotem totem = order.get(i);

            StringBuilder line = new StringBuilder();

            line.append(i + 1)
                    .append(") ")
                    .append(totem.getPlayerName());

            if (totem.compare(cliContext.getTotem())) {
                line.append(" (you)");
            }

            if (i == 0) {
                line.append(" [first]");
            }

            CLIConsole.println(line.toString());
        }
    }

    /**
     * Sets the server connection used by the CLI frontend.
     *
     * @param connectionToServer the connection used to send requests to the server
     * @throws IllegalArgumentException if {@code connectionToServer} is {@code null}
     */
    public void setConnectionToServer(IConnectionToServer connectionToServer) {
        if (connectionToServer == null) {
            throw new IllegalArgumentException("connectionToServer cannot be null");
        }

        this.connectionToServer = connectionToServer;
    }
}