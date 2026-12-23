package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

/**
 * Defines the operations used to send game and connection updates to a client.
 * <p>
 * Implementations forward updates about game progress, player state, events,
 * errors, reconnections, and connection status.
 * </p>
 */
public interface IConnection {

    /**
     * Sends the initial game state to the client.
     *
     * @param gameStateDTO the initial game state
     */
    void updateStartGame(GameStateDTO gameStateDTO);

    /**
     * Sends a player position update to the client.
     *
     * @param totemDTO the totem of the player who selected the position
     * @param position the selected position
     */
    void updateSetPosition(TotemDTO totemDTO, Integer position);

    /**
     * Sends an end-round update to the client.
     *
     * @param gameStateDTO the game state at the end of the round
     * @param roundNumber the ended round number
     */
    void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber);

    /**
     * Sends the final scoring results to the client.
     *
     * @param scoringResultsDTO the final scoring results
     */
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);

    /**
     * Sends a card-choice update to the client.
     *
     * @param totemDTO the totem of the player who chose the cards
     * @param cardDTOList the selected cards
     * @param newFoodPoints the player's updated food points
     * @param newPrestigePoints the player's updated prestige points
     */
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints);

    /**
     * Sends a pong update to the client.
     */
    void updatePong();

    /**
     * Sends a successful connection update to the client.
     *
     * @param totem the totem assigned to the accepted connection
     */
    void updateAcceptedConnection(Totem totem);

    /**
     * Sends a new-player update to the client.
     *
     * @param totemDTO the totem of the new player
     */
    void updateAddNewPlayer(TotemDTO totemDTO);

    /**
     * Sends a player-state update to the client.
     *
     * @param totemDTO the totem of the player whose state changed
     * @param playerState the new player state
     */
    void updatePlayerState(TotemDTO totemDTO, PlayerState playerState);

    /**
     * Sends an event-application update to the client.
     *
     * @param eventEffects the effects produced by the applied event
     * @param eventCardDTO the event card that was applied
     */
    void updateEventApplied(List<EventEffect> eventEffects, CardDTO eventCardDTO);

    /**
     * Sends the updated player-turn order to the client.
     *
     * @param playerTurns the updated player turns
     */
    void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns);

    /**
     * Sends a game error update to the client.
     *
     * @param error the game exception to report
     */
    void updateError(GameException error);

    /**
     * Notifies the client that the game is waiting for player reconnections.
     */
    void updatePlayerWaitingForReconnecting();

    /**
     * Sends a player-reconnected update to the client.
     *
     * @param totemDTO the totem of the reconnected player
     */
    void updatePlayerReconnected(TotemDTO totemDTO);

    /**
     * Sends a player-disconnected update to the client.
     *
     * @param totemDTO the totem of the disconnected player
     * @param currentGamePhase the game phase in which the disconnection occurred
     */
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase currentGamePhase);

    /**
     * Sends a player-activated update to the client.
     *
     * @param gameStateDTO the current game state sent to the activated player
     * @param totem the totem of the activated player
     */
    void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem);

    /**
     * Indicates whether this connection is closed.
     *
     * @return {@code true} if the connection is closed, {@code false} otherwise
     */
    Boolean isClosed();

    /**
     * Closes the underlying connection and releases associated resources.
     */
    default void close() {
    }
}