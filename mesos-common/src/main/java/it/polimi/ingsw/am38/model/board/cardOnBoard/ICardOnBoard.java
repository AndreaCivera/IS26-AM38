package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.observers.event.ICardOnBoardListeningToEvent;

import it.polimi.ingsw.am38.model.observers.playerturn.ICardOnBoardListeningToPlayerTurn;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.card.characters.Characters;

import java.util.List;

/**
 * Defines the behavior of the card area on the game board.
 * <p>
 * The card area contains the cards currently available on the board and manages
 * the operations related to their initialization and selection during the game.
 * </p>
 *
 * <p>
 * This interface extends {@link ICardOnBoardListeningToEvent} and
 * {@link ICardOnBoardListeningToPlayerTurn}, meaning that the card area exposes
 * the information and operations required by both event logic and player turn
 * logic.
 * </p>
 */
public interface ICardOnBoard extends ICardOnBoardListeningToEvent, ICardOnBoardListeningToPlayerTurn {

    /**
     * Initializes the card area of the board according to the given game configuration.
     * <p>
     * The configuration may define parameters such as the number of players,
     * the initial cards to place on the board, or other setup information needed
     * to prepare the card area for the game.
     * </p>
     *
     * @param config the game configuration used to initialize the card area
     */
    void init(GameConfiguration config);

    /**
     * Draws or selects a set of cards from the board according to the specified action.
     * <p>
     * The provided {@link Action} determines how many cards may be selected from
     * the available board rows. The selected cards are passed as two separate lists:
     * one for {@link Characters} cards and one for {@link Building} cards.
     * </p>
     *
     * <p>
     * Implementations should verify that the selected cards are compatible with
     * the given action, for example by checking the maximum number of cards allowed
     * from each row and ensuring that the selected cards are actually available
     * on the board.
     * </p>
     *
     * @param action the action that defines the selection constraints
     * @param selectedCharacters the list of selected character cards
     * @param selectedBuildings the list of selected building cards
     *
     * @throws NoValidActionException if the selected cards do not match the constraints
     *                                imposed by the action or are otherwise invalid
     */
    void drawSetOfCard(
            Action action,
            List<Characters> selectedCharacters,
            List<Building> selectedBuildings
    ) throws NoValidActionException;


    /**
     * Returns all event cards currently available on the board.
     *
     * @return the list of all available event cards
     */
    List<Event> getAllEvents();
}