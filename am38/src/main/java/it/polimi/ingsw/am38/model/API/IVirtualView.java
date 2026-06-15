package it.polimi.ingsw.am38.model.API;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

/**
 * Defines the operations exposed by the virtual view to notify clients
 * about game updates and events.
 * <p>
 * Implementations of this interface are responsible for receiving updates
 * from the model/controller layer and forwarding them to the appropriate
 * client-side view.
 * </p>
 */
public interface IVirtualView {

    /**
     * Notifies that the game has started and provides the initial game state.
     *
     * @param gameStateDTO the initial game state
     */
    void updateStartGame(GameStateDTO gameStateDTO);

    /**
     * Notifies that a player has been assigned a position.
     *
     * @param totemDTO the DTO identifying the player
     * @param position the assigned position
     */
    void updateSetPosition(TotemDTO totemDTO, Integer position);

    /**
     * Notifies that a round has ended and provides the updated game state.
     *
     * @param gameStateDTO the game state at the end of the round
     * @param roundNumber the number of the round that has ended
     */
    void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber);

    /**
     * Notifies that the game has ended and provides the final scoring results.
     *
     * @param scoringResultsDTO the final scoring results
     */
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);

    /**
     * Notifies that a player has chosen cards and provides the updated score values.
     *
     * @param totemDTO the DTO identifying the player
     * @param cardDTOList the list of chosen cards
     * @param newFoodPoints the player's updated food points
     * @param newPrestigePoints the player's updated prestige points
     */
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints);

    /**
     * Notifies that a game exception has occurred.
     *
     * @param gameException the exception to be communicated
     */
    void updateGameException(GameException gameException);

    /**
     * Notifies that a player has disconnected during the specified game phase.
     *
     * @param totemDTO the DTO identifying the disconnected player
     * @param gamePhase the game phase during which the disconnection occurred
     */
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase);

    /**
     * Notifies that an event card has been applied and provides its effects.
     *
     * @param eventEffects the list of effects produced by the event
     * @param event the event card that was applied
     */
    void updateEventApplied(List<EventEffect> eventEffects, CardDTO event);


    void updateNewPlayerOrder(List<PlayerTurnDTO> playerTurnDTOList);

    /**
     * Reactivates a reconnected player and provides the current game state.
     *
     * @param totem the totem identifying the reconnected player
     * @param gameStateDTO the current game state to synchronize the player
     */
    void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO);
}