package it.polimi.ingsw.am38.client.network.api;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerTurn;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

/**
 * Defines the operations used by the client network layer to notify the frontend.
 *
 * <p>This interface acts as the boundary between the client communication layer and
 * the user interface. Implementations receive updates about game state changes,
 * lobby state changes, connection events, errors, reconnection flows and database
 * scoring results.</p>
 */
public interface ClientFrontend {

    /**
     * Notifies the frontend that the game has started.
     *
     * @param gameState the initial virtual game state
     */
    void onStartGame(VirtualGameState gameState);

    /**
     * Notifies the frontend that a player has set a position.
     *
     * @param totem the virtual totem of the player whose position changed
     * @param position the selected position
     */
    void onSetPosition(VirtualTotem totem, Integer position);

    /**
     * Notifies the frontend that a round has ended.
     *
     * @param roundNumber the number of the round that has ended
     */
    void onRoundEnded(Integer roundNumber);

    /**
     * Notifies the frontend that the game has ended and provides the final scoring results.
     *
     * @param roundNumber the number of the final round
     * @param scoringResults the final scoring results
     */
    void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults);

    /**
     * Notifies the frontend that a player must choose one or more cards.
     *
     * @param totem the virtual totem of the player involved in the choice
     * @param cards the list of available card identifiers
     * @param newFoodPoint the updated amount of food points
     * @param newPrestigePoint the updated amount of prestige points
     */
    void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint);

    /**
     * Notifies the frontend that an event card has been applied.
     *
     * @param events the list of effects produced by the event
     * @param cardId the identifier of the applied event card
     */
    void onEventApplied(List<EventEffect> events, CardId cardId);

    /**
     * Notifies the frontend that a game-related exception occurred.
     *
     * @param gameException the game exception to display or handle
     */
    void onGameException(GameException gameException);

    /**
     * Notifies the frontend that the client has received the available lobby list.
     *
     * @param gameParameters the list of available game lobby configurations
     */
    void onConnectionToLobby(List<GameParameters> gameParameters);

    /**
     * Notifies the frontend that a new player has connected to the lobby or game.
     *
     * @param totem the virtual totem of the newly connected player
     */
    void onNewPlayerConnected(VirtualTotem totem);

    /**
     * Notifies the frontend that the connection has been accepted by the server.
     *
     * @param totem the totem assigned to the client player
     */
    void onAcceptedConnection(Totem totem);

    /**
     * Notifies the frontend that a player's state has changed.
     *
     * @param playerState the new player state
     * @param totem the virtual totem of the player whose state changed
     */
    void onNewPlayerState(PlayerState playerState, VirtualTotem totem);

    /**
     * Notifies the frontend that a socket connection error occurred.
     */
    void onSocketConnectionError();

    /**
     * Notifies the frontend that an RMI connection error occurred.
     */
    void onRmiConnectionError();

    /**
     * Notifies the frontend that a connection-related error occurred.
     *
     * @param errorType the type of connection error
     */
    void onConnectionError(ConnectionErrorType errorType);

    /**
     * Notifies the frontend with the current players and their states in the lobby.
     *
     * @param playerInLobby a map associating each virtual totem with its player state
     */
    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby);

    /**
     * Notifies the frontend with leaderboard results retrieved from the database.
     *
     * @param scoringResults the leaderboard entries retrieved from the database
     */
    void onDatabaseScoring(List<GameResultEntry> scoringResults);

    /**
     * Notifies the frontend that a player has disconnected.
     *
     * @param totem the virtual totem of the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase);

    /**
     * Notifies the frontend that a player has reconnected.
     *
     * @param totem the virtual totem of the reconnected player
     */
    void onPlayerReconnected(VirtualTotem totem);

    /**
     * Notifies the frontend that it must reset its state after a disconnection.
     */
    void onResetAfterDisconnection();

    /**
     * Notifies the frontend that the player's reconnection has been accepted.
     *
     * <p>The notification includes the player's totem and the current virtual game
     * state, allowing the frontend to rebuild its local view after reconnection.</p>
     *
     * @param totem the totem of the reconnected player
     * @param gameState the current virtual game state
     */
    void onPlayerReconnectionAccepted(Totem totem, VirtualGameState gameState);

    /**
     * Notifies the frontend that the client is waiting for reconnection activation.
     */
    void onReconnectionWaiting();

    /**
     * Notifies the frontend that the player turn order has changed.
     *
     * @param playerOrder the updated player turn order
     */
    void onNewPlayerOrder(List<VirtualPlayerTurn> playerOrder);
}