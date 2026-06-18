package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerTurn;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameStateEndRound;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.List;
import java.util.Map;

/**
 * Defines the callbacks used by the client networking layer to update the view.
 *
 * <p>This interface represents the client-side view contract used after server
 * messages have been received, parsed and converted into virtual model objects.
 * Implementations are responsible for displaying game updates, lobby updates,
 * connection events, errors, reconnection events and leaderboard results.</p>
 */
public interface IView {

    /**
     * Notifies the view that the game has started.
     *
     * @param gameState the initial virtual game state
     */
    void onStartGame(VirtualGameState gameState);

    /**
     * Notifies the view that a player has placed or moved their totem to a position.
     *
     * @param totem the virtual totem of the player
     * @param position the selected position
     */
    void onSetPosition(VirtualTotem totem, Integer position);

    /**
     * Notifies the view that a round has ended.
     *
     * @param gameState the virtual game state containing end-of-round information
     * @param roundNumber the number of the round that has ended
     */
    void onRoundEnded(VirtualGameStateEndRound gameState, Integer roundNumber);

    /**
     * Notifies the view that the game has ended.
     *
     * @param scoringResults the final scoring results
     */
    void onEndGame(ScoringResultsDTO scoringResults);

    /**
     * Notifies the view that a player must choose cards.
     *
     * @param totem the virtual totem of the player involved in the choice
     * @param cards the list of available card identifiers
     * @param newFoodPoints the updated amount of food points
     * @param newPrestigePoints the updated amount of prestige points
     */
    void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoints, Integer newPrestigePoints);

    /**
     * Notifies the view that an event card has been applied.
     *
     * @param events the effects produced by the event on the players
     * @param cardId the identifier of the applied event card
     */
    void onEventApplied(List<EventEffect> events, CardId cardId);

    /**
     * Notifies the view that a game-related exception occurred.
     *
     * @param gameException the game exception to handle or display
     */
    void onGameException(GameException gameException);

    /**
     * Notifies the view with the list of available game lobbies.
     *
     * @param gameParameters the available lobby configurations
     */
    void onConnectionToLobby(List<GameParameters> gameParameters);

    /**
     * Notifies the view that a new player has connected.
     *
     * @param totem the virtual totem of the newly connected player
     */
    void onNewPlayerConnected(VirtualTotem totem);

    /**
     * Notifies the view that the server accepted the client connection.
     *
     * @param totem the totem assigned to the local player
     */
    void onAcceptedConnection(Totem totem);

    /**
     * Notifies the view that a player's state has changed.
     *
     * @param playerState the new player state
     * @param totem the virtual totem of the player whose state changed
     */
    void onNewPlayerState(PlayerState playerState, VirtualTotem totem);

    /**
     * Notifies the view that a socket connection error occurred.
     */
    void onSocketConnectionError();

    /**
     * Notifies the view that an RMI connection error occurred.
     */
    void onRmiConnectionError();

    /**
     * Notifies the view that a connection-related error occurred.
     *
     * @param errorType the type of connection error
     */
    void onConnectionError(ConnectionErrorType errorType);

    /**
     * Notifies the view with the current players in the lobby and their states.
     *
     * @param playerInLobby a map associating each virtual totem with its player state
     */
    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby);

    /**
     * Notifies the view with leaderboard results retrieved from the database.
     *
     * @param leaderBoard the leaderboard entries returned by the server
     */
    void onDatabaseScoring(List<GameResultEntry> leaderBoard);

    /**
     * Notifies the view that a player has reconnected.
     *
     * @param totem the virtual totem of the reconnected player
     */
    void onPlayerReconnected(VirtualTotem totem);

    /**
     * Notifies the view that the local player's reconnection has been accepted.
     *
     * <p>The provided virtual game state allows the view to restore the current game
     * situation after reconnection.</p>
     *
     * @param totem the totem of the reconnected local player
     * @param virtualGameState the current virtual game state
     */
    void onPlayerReconnectionAccepted(Totem totem, VirtualGameState virtualGameState);

    /**
     * Notifies the view that a player has disconnected.
     *
     * @param totem the virtual totem of the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     */
    void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase);

    /**
     * Notifies the view that the client is waiting for reconnection activation.
     */
    void onReconnectionWaiting();

    /**
     * Notifies the view that it should reset its state after a disconnection.
     */
    void onResetAfterDisconnection();

    /**
     * Notifies the view that the player turn order has changed.
     *
     * @param playerTurns the updated player turn order
     */
    void onNewPlayerOrder(List<VirtualPlayerTurn> playerTurns);
}