package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

/**
 * Defines the operations used to update the command-line user interface.
 *
 * <p>Implementations of this interface receive game updates, lobby updates,
 * connection events, player state changes, scoring results and error notifications,
 * then render them in the user interface.</p>
 */
public interface UIUpdater {

    /**
     * Handles the start of a game.
     *
     * @param gameState the initial virtual game state
     */
    void onStartGame(VirtualGameState gameState);

    /**
     * Handles the waiting state after a reconnection request has been accepted.
     */
    void onReconnectionWaiting();

    /**
     * Handles a failure while connecting to the server.
     */
    void onConnectionServerFailed();

    /**
     * Handles a connection exception returned by the server.
     *
     * @param connectionException the connection error type
     */
    void onConnectionException(ConnectionErrorType connectionException);

    /**
     * Handles the acceptance of the current player into a game.
     *
     * @param totem the totem assigned to the player
     */
    void onAcceptedInGame(Totem totem);

    /**
     * Handles the placement of a totem on the bidding trail.
     *
     * @param totem the virtual totem that has been placed
     * @param position the selected bidding trail position
     */
    void onSetPosition(VirtualTotem totem, Integer position);

    /**
     * Handles the end of a round.
     *
     * @param gameState the updated virtual game state
     * @param roundNumber the number of the round that ended
     */
    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    /**
     * Handles the end of the game.
     *
     * @param scoringResults the final scoring results
     */
    void onEndGame(ScoringResultsDTO scoringResults);

    /**
     * Handles a player's card selection.
     *
     * @param totem the virtual totem of the player who chose the cards
     * @param cards the selected card identifiers
     * @param newFoodPoint the updated amount of food points after the selection
     * @param newPrestigePoint the updated amount of prestige points after the selection
     */
    void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint);

    /**
     * Handles a game exception.
     *
     * @param gameException the game exception to display
     */
    void onGameException(GameException gameException);

    /**
     * Handles the list of players currently connected to the lobby.
     *
     * @param totems a map associating each virtual totem with its current player state
     */
    void onConnectionToLobby(Map<VirtualTotem, PlayerState> totems);

    /**
     * Handles the connection of a new player.
     *
     * @param totem the virtual totem of the connected player
     */
    void onNewPlayerConnected(VirtualTotem totem);

    /**
     * Handles a player becoming ready to play.
     *
     * @param totem the virtual totem of the ready player
     */
    void onReadyToPlay(VirtualTotem totem);

    /**
     * Handles a player disconnection.
     *
     * @param totem the virtual totem of the disconnected player
     */
    void onPlayerDisconnected(VirtualTotem totem);

    /**
     * Handles a player reconnection.
     *
     * @param totem the virtual totem of the reconnected player
     */
    void onPlayerReconnected(VirtualTotem totem);

    /**
     * Handles the list of available game lobbies.
     *
     * @param gameParametersList the available game lobby parameters
     */
    void onShowLobby(List<GameParameters> gameParametersList);

    /**
     * Handles the effects applied by an event card.
     *
     * @param eventEffects the list of event effects applied to players
     * @param cardId the identifier of the event card
     */
    void onEventApplied(List<EventEffect> eventEffects, CardId cardId);

    /**
     * Handles database leaderboard results.
     *
     * @param scoringResults the database scoring entries
     */
    void onDatabaseScoring(List<GameResultEntry> scoringResults);

    /**
     * Handles the reset of the UI after a disconnection.
     */
    void onResetAfterDisconnection();
}