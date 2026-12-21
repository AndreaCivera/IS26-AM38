package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.card.characters.Characters;

/**
 * Defines a visitor interface for adding different types of cards to a card container.
 * <p>
 * This interface follows the Visitor pattern by providing overloaded methods for
 * each supported card type. Each card type can be handled through its specific
 * {@code addCard} method without requiring explicit type checks in the caller.
 * </p>
 *
 * <p>
 * Implementations of this interface are responsible for defining how each card
 * type is added or processed.
 * </p>
 */
public interface ICardVisitor {

    /**
     * Adds or processes a character card.
     *
     * @param characters the character card to add or process
     */
    void addCard(Characters characters);

    /**
     * Adds or processes an event card.
     *
     * @param event the event card to add or process
     */
    void addCard(Event event);

    /**
     * Adds or processes a building card.
     *
     * @param building the building card to add or process
     */
    void addCard(Building building);
}