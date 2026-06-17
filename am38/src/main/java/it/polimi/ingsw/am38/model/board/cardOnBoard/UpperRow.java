package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the upper row of cards on the game board.
 * <p>
 * The upper row contains the cards currently available in the upper part of
 * the board. Cards are stored in separate collections according to their type:
 * {@link Characters}, {@link Event}, and {@link Building}.
 * </p>
 *
 * <p>
 * This class provides methods to retrieve each collection of cards and to add
 * new cards to the correct list based on their type.
 * </p>
 */
public class UpperRow {

    /**
     * The list of character cards currently placed in the upper row.
     */
    private final List<Characters> charactersCards;

    /**
     * The list of event cards currently placed in the upper row.
     */
    private final List<Event> eventCards;

    /**
     * The list of building cards currently placed in the upper row.
     */
    private final List<Building> buildingCards;

    /**
     * Creates an empty upper row.
     * <p>
     * All card lists are initialized as empty {@link ArrayList}s.
     * </p>
     */
    public UpperRow() {
        this.charactersCards = new ArrayList<>();
        this.eventCards = new ArrayList<>();
        this.buildingCards = new ArrayList<>();
    }

    /**
     * Returns the character cards currently placed in the upper row.
     *
     * @return the list of character cards in the upper row
     */
    public List<Characters> getCharacters() {
        return charactersCards;
    }

    /**
     * Returns the event cards currently placed in the upper row.
     *
     * @return the list of event cards in the upper row
     */
    public List<Event> getEvents() {
        return eventCards;
    }

    /**
     * Returns the building cards currently placed in the upper row.
     *
     * @return the list of building cards in the upper row
     */
    public List<Building> getBuildings() {
        return buildingCards;
    }

    /**
     * Adds a character card to the upper row.
     *
     * @param character the character card to add
     */
    public void addCard(Characters character) {
        charactersCards.add(character);
    }

    /**
     * Adds an event card to the upper row.
     *
     * @param event the event card to add
     */
    public void addCard(Event event) {
        eventCards.add(event);
    }

    /**
     * Adds a building card to the upper row.
     *
     * @param building the building card to add
     */
    public void addCard(Building building) {
        buildingCards.add(building);
    }
}