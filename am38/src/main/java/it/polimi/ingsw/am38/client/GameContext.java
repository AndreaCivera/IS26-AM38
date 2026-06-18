package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.reconnection.ConnectionToken;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.reconnection.TokenLoader;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.view.ClientSessionContext;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.gamestate.TurnType;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Maintains and updates the client-side game context.
 *
 * <p>This class implements {@link IView} and acts as an intermediate layer between
 * the client networking update handler and the {@link ClientFrontend}. It receives
 * server updates, applies them to the local {@link VirtualGameState} and forwards
 * the corresponding notifications to the frontend.</p>
 *
 * <p>The context also stores session-related information through
 * {@link ClientSessionContext}, including the local player's {@link Totem} and the
 * current virtual game state. When a connection is accepted, a reconnection token is
 * persisted using {@link TokenLoader}.</p>
 */
public class GameContext implements IView {

    private final ClientSessionContext sessionContext;
    private final ClientFrontend frontend;
    private Integer currentRoundNumber;
    private VirtualGameState virtualGameState;

    /**
     * Creates a new game context.
     *
     * <p>The virtual game state is initialized to {@code null}, the current round
     * number is initialized to {@code 0} and the session context is reset.</p>
     *
     * @param sessionContext the client session context used to store session state
     * @param frontend the frontend notified after local state updates
     * @throws IllegalArgumentException if {@code sessionContext} or {@code frontend} is {@code null}
     */
    public GameContext(ClientSessionContext sessionContext, ClientFrontend frontend) {
        if (sessionContext == null) {
            throw new IllegalArgumentException("sessionContext cannot be null");
        }
        if (frontend == null) {
            throw new IllegalArgumentException("Frontend cannot be null");
        }

        this.sessionContext = sessionContext;
        this.frontend = frontend;
        this.virtualGameState = null;
        this.currentRoundNumber = 0;

        this.sessionContext.setVirtualGameState(null);
    }

    /**
     * Handles the start of the game.
     *
     * <p>The received virtual game state is stored locally and in the session context.
     * If player hands are available, an initial regular turn order is created from
     * the players in the game state. The frontend is then notified.</p>
     *
     * @param startGameVirtualGameState the initial virtual game state received from the server
     */
    @Override
    public void onStartGame(VirtualGameState startGameVirtualGameState) {
        this.virtualGameState = startGameVirtualGameState;
        this.sessionContext.setVirtualGameState(startGameVirtualGameState);

        if (virtualGameState.getPlayerHands() != null) {
            startGameVirtualGameState.setTotemsOrder(
                    new LinkedList<>(
                            virtualGameState.getPlayerHands()
                                    .stream()
                                    .map(x -> new VirtualPlayerTurn(x.getTotem(), TurnType.REGULAR))
                                    .toList()
                    )
            );
        }

        frontend.onStartGame(this.virtualGameState);
    }

    /**
     * Handles a player position update.
     *
     * <p>The matching bidding cell is updated with the specified totem, the first
     * player turn is removed from the local order and the frontend is notified.</p>
     *
     * @param totem the virtual totem of the player who selected the position
     * @param position the selected bidding trail position
     */
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        virtualGameState.getBiddingTrail()
                .getBiddingCells().stream().filter(cell -> cell.getPosition().equals(position))
                .findFirst().ifPresent(virtualBiddingCell -> {
                    virtualBiddingCell.setTotem(totem);
                });
        removeFirstTotemFromOrder();

        frontend.onSetPosition(totem, position);
    }

    /**
     * Handles the end of a round.
     *
     * <p>The current round number is updated, bidding cells are cleared, board rows
     * are replaced with the new rows received from the server and each player's food
     * and prestige points are refreshed. If a new era can be computed from the new
     * card rows, the local board era is updated.</p>
     *
     * @param gameState the virtual end-round game state
     * @param roundNumber the number of the round that has ended
     */
    @Override
    public void onRoundEnded(VirtualGameStateEndRound gameState, Integer roundNumber) {
        this.currentRoundNumber = roundNumber;

        virtualGameState.getBiddingTrail().clearBiddingCells();

        virtualGameState.getCardOnBoard().setVirtualBottomRow(new VirtualBottomRow(gameState.getBottomBuildings(), gameState.getBottomEvents(), gameState.getBottomCharacters()));
        virtualGameState.getCardOnBoard().setVirtualUpperRow(new VirtualUpperRow(gameState.getUpperBuildings(), gameState.getUpperEvents(), gameState.getUpperCharacters()));

        for (VirtualPlayerHand virtualPlayerHand : virtualGameState.getPlayerHands()) {
            virtualPlayerHand.getVirtualScoringTable().setPrestigePoints(
                    new PrestigePoint(gameState.getNewPrestigePoints().get(virtualPlayerHand.getTotem()))
            );
            virtualPlayerHand.getVirtualScoringTable().setFoodPoints(
                    new FoodPoint(gameState.getNewFoodPoints().get(virtualPlayerHand.getTotem()))
            );
        }

        OptionalInt newEra = gameState.getCurrentEra();
        if (newEra.isPresent()) {
            virtualGameState.getCardOnBoard().setEra(newEra.getAsInt());
        }

        frontend.onRoundEnded(roundNumber);
    }

    /**
     * Handles the end of the game.
     *
     * @param scoringResults the final scoring results received from the server
     */
    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        frontend.onEndGame(
                this.currentRoundNumber,
                scoringResults
        );
    }

    /**
     * Handles a card choice update.
     *
     * <p>The selected cards are added to the corresponding player hand, removed from
     * the virtual board rows and the player's food and prestige points are updated.
     * The first player turn is then removed from the local order.</p>
     *
     * @param totem the virtual totem of the player who chose the cards
     * @param cards the selected card identifiers
     * @param newFoodPoint the updated food points of the player
     * @param newPrestigePoint the updated prestige points of the player
     * @throws RuntimeException if no matching player hand is found
     */
    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint) {
        VirtualPlayerHand playerHand = virtualGameState.getPlayerHands()
                .stream()
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(RuntimeException::new);

        playerHand.addAllCards(cards);

        VirtualCardOnBoard board = virtualGameState.getCardOnBoard();

        board.getVirtualUpperRow().getCharacters().removeAll(cards);
        board.getVirtualUpperRow().getBuildings().removeAll(cards);
        board.getVirtualUpperRow().getEvents().removeAll(cards);

        board.getVirtualBottomRow().getCharacters().removeAll(cards);
        board.getVirtualBottomRow().getBuildings().removeAll(cards);
        board.getVirtualBottomRow().getEvents().removeAll(cards);

        VirtualScoringTable virtualScoringTable = playerHand.getVirtualScoringTable();

        virtualScoringTable.setFoodPoints(new FoodPoint(newFoodPoint));
        virtualScoringTable.setPrestigePoints(new PrestigePoint(newPrestigePoint));

        removeFirstTotemFromOrder();

        frontend.onChooseCard(totem, cards, newFoodPoint, newPrestigePoint);
    }

    /**
     * Handles the application of an event card.
     *
     * <p>For each affected player, the local food and prestige points are updated.
     * The event card is then removed from the virtual board and the frontend is
     * notified.</p>
     *
     * @param events the effects applied to players
     * @param cardId the identifier of the applied event card
     */
    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        for (EventEffect event : events) {
            virtualGameState.getPlayerHands()
                    .stream()
                    .filter(hand ->
                            hand.getTotem().getPlayerName().equals(event.getTotem().getPlayerName())
                                    && hand.getTotem().getColorType().equals(event.getTotem().getColorType())
                    )
                    .findFirst()
                    .ifPresent(hand -> {
                        hand.getScoringTable().setPrestigePoints(
                                new PrestigePoint(event.getNewPrestigePoint())
                        );

                        hand.getScoringTable().setFoodPoints(
                                new FoodPoint(event.getNewFoodPoint())
                        );
                    });
        }
        virtualGameState.getCardOnBoard().removeCard(cardId);

        frontend.onEventApplied(events, cardId);
    }

    /**
     * Handles a game-related exception received from the server.
     *
     * @param gameException the game exception to forward to the frontend
     */
    @Override
    public void onGameException(GameException gameException) {
        frontend.onGameException(gameException);
    }

    /**
     * Handles the list of available game lobbies.
     *
     * @param gameParameters the available game lobby configurations
     */
    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        frontend.onConnectionToLobby(gameParameters);
    }

    /**
     * Handles a new-player-connected notification.
     *
     * @param totem the virtual totem of the newly connected player
     */
    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        frontend.onNewPlayerConnected(totem);
    }

    /**
     * Handles confirmation that the local player's connection has been accepted.
     *
     * <p>The assigned totem is stored in the session context. A reconnection token is
     * also created and persisted using configuration values loaded from
     * {@code config.properties}.</p>
     *
     * @param totem the totem assigned to the local player
     */
    @Override
    public void onAcceptedConnection(Totem totem) {
        sessionContext.setTotem(totem);

        try {
            Integer tokenSession =
                    new ConfigLoader("config.properties")
                            .getInt("network.client.sessiontoken.seconds");

            String fileName =
                    new ConfigLoader("config.properties")
                            .getString("network.client.sessionfile");

            TokenLoader.writeToken(
                    new ConnectionToken(totem, sessionContext.getGameName(), tokenSession),
                    fileName
            );

        } catch (IOException e) {
            System.err.println("Error loading config file");
        }

        frontend.onAcceptedConnection(totem);
    }

    /**
     * Handles a player state update.
     *
     * @param playerState the new player state
     * @param totem the virtual totem of the player whose state changed
     */
    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        frontend.onNewPlayerState(playerState, totem);
    }

    /**
     * Handles a socket connection error.
     */
    @Override
    public void onSocketConnectionError() {
        frontend.onSocketConnectionError();
    }

    /**
     * Handles an RMI connection error.
     */
    @Override
    public void onRmiConnectionError() {
        frontend.onRmiConnectionError();
    }

    /**
     * Handles a connection-related error.
     *
     * @param errorType the type of connection error
     */
    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        frontend.onConnectionError(errorType);
    }

    /**
     * Handles the current list of players in the lobby.
     *
     * @param playerInLobby a map associating each virtual totem with its player state
     */
    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        frontend.onShowPlayerInLobby(playerInLobby);
    }

    /**
     * Removes the first turn entry from the local player turn order.
     *
     * <p>If the turn order is {@code null} or empty, no action is performed.</p>
     */
    private void removeFirstTotemFromOrder() {
        List<VirtualPlayerTurn> totemsOrder = virtualGameState.getPlayerTurnOrder();

        if (totemsOrder != null && !totemsOrder.isEmpty()) {
            totemsOrder.removeFirst();
        }
    }

    /**
     * Handles leaderboard results retrieved from the database.
     *
     * @param leaderBoard the leaderboard entries returned by the server
     */
    @Override
    public void onDatabaseScoring(List<GameResultEntry> leaderBoard) {
        frontend.onDatabaseScoring(leaderBoard);
    }

    /**
     * Handles a player-reconnected notification.
     *
     * @param totem the virtual totem of the reconnected player
     */
    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        frontend.onPlayerReconnected(totem);
    }

    /**
     * Handles successful reconnection of the local player.
     *
     * <p>The received game state replaces the current local state and is stored in
     * the session context together with the reconnected player's totem.</p>
     *
     * @param totem the totem of the reconnected local player
     * @param virtualGameState the current virtual game state received after reconnection
     */
    @Override
    public void onPlayerReconnectionAccepted(Totem totem, VirtualGameState virtualGameState) {

        this.virtualGameState = virtualGameState;
        this.sessionContext.setTotem(totem);
        this.sessionContext.setVirtualGameState(virtualGameState);

        frontend.onPlayerReconnectionAccepted(totem, virtualGameState);
    }

    /**
     * Handles a player-disconnected notification.
     *
     * <p>If the disconnection occurs in the lobby, or before the first round is known,
     * the event is simply forwarded. Otherwise, the disconnected player's totem is
     * removed from the local bidding trail before notifying the frontend.</p>
     *
     * @param totem the virtual totem of the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {
        if (gamePhase == GamePhase.IN_LOBBY) {
            frontend.onPlayerDisconnected(totem, gamePhase);
            return;
        }

        if (currentRoundNumber == 0) {
            frontend.onPlayerDisconnected(totem, gamePhase);
            return;
        }

        virtualGameState.getBiddingTrail().removeTotem(totem);

        frontend.onPlayerDisconnected(totem, gamePhase);
    }

    /**
     * Handles a reconnection-waiting notification.
     */
    @Override
    public void onReconnectionWaiting() {
        frontend.onReconnectionWaiting();
    }

    /**
     * Resets the local context after disconnection.
     *
     * <p>The virtual game state and current round number are reset, the session
     * context clears the stored game state and totem, and the frontend is notified.</p>
     */
    @Override
    public void onResetAfterDisconnection() {
        this.virtualGameState = null;
        this.currentRoundNumber = 0;
        sessionContext.setVirtualGameState(null);
        sessionContext.setTotem(null);
        frontend.onResetAfterDisconnection();
    }

    /**
     * Handles an update containing the new player turn order.
     *
     * <p>The local virtual game state is updated with the received order before the
     * frontend is notified.</p>
     *
     * @param playerTurns the updated player turn order
     */
    @Override
    public void onNewPlayerOrder(List<VirtualPlayerTurn> playerTurns) {
        virtualGameState.setTotemsOrder(playerTurns);
        frontend.onNewPlayerOrder(playerTurns);
    }
}