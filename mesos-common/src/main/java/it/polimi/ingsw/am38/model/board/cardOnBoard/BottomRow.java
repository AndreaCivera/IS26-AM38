package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the bottom row of cards on the game board.
 * <p>
 * The bottom row contains the cards currently available in the lower part of
 * the board. Cards are divided by type into three separate collections:
 * {@link Characters}, {@link Event}, and {@link Building}.
 * </p>
 *
 * <p>
 * This class provides methods to retrieve each card collection and to add new
 * cards to the appropriate list according to their type.
 * </p>
 */
public class BottomRow {

    /**
     * The list of character cards currently placed in the bottom row.
     */
    private final List<Characters> charactersCards;

    /**
     * The list of event cards currently placed in the bottom row.
     */
    private final List<Event> eventCards;

    /**
     * The list of building cards currently placed in the bottom row.
     */
    private final List<Building> buildingCards;

    /**
     * Creates an empty bottom row.
     * <p>
     * All card lists are initialized as empty {@link ArrayList}s.
     * </p>
     */
    public BottomRow() {
        this.charactersCards = new ArrayList<>();
        this.eventCards = new ArrayList<>();
        this.buildingCards = new ArrayList<>();
    }

    /**
     * Returns the character cards currently placed in the bottom row.
     *
     * @return the list of character cards in the bottom row
     */
    public List<Characters> getCharacters() {
        return charactersCards;
    }

    /**
     * Returns the event cards currently placed in the bottom row.
     *
     * @return the list of event cards in the bottom row
     */
    public List<Event> getEvents() {
        return eventCards;
    }

    /**
     * Returns the building cards currently placed in the bottom row.
     *
     * @return the list of building cards in the bottom row
     */
    public List<Building> getBuildings() {
        return buildingCards;
    }

    /**
     * Adds a character card to the bottom row.
     *
     * @param drawnCard the character card to add
     */
    public void addCard(Characters drawnCard) {
        charactersCards.add(drawnCard);
    }

    /**
     * Adds an event card to the bottom row.
     *
     * @param drawnCard the event card to add
     */
    public void addCard(Event drawnCard) {
        eventCards.add(drawnCard);
    }

    /**
     * Adds a building card to the bottom row.
     *
     * @param drawnCard the building card to add
     */
    public void addCard(Building drawnCard) {
        buildingCards.add(drawnCard);
    }
}