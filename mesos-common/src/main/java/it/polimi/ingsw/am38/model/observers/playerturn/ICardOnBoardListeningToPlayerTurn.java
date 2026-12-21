package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;

import java.util.List;

/**
 * Defines the operations that a card-on-board component must expose
 * in response to player turn updates.
 * <p>
 * Implementations of this interface are notified when a player selects
 * a set of cards from the board according to a specific action.
 * </p>
 */
public interface ICardOnBoardListeningToPlayerTurn {

    /**
     * Removes the selected set of cards from the board according to the given action.
     *
     * @param action the action that determines how many cards can be drawn
     *               from each row
     * @param selectedCharacters the list of selected character cards
     * @param selectedBuildings the list of selected building cards
     */
    void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings);
}