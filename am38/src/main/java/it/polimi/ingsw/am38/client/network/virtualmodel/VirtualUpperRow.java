package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the virtual upper row of cards on the board.
 * <p>
 * The row stores cards grouped by type: buildings, events and characters.
 * It also provides methods to access, update and remove cards from these groups.
 */
public class VirtualUpperRow {

    /**
     * Building cards currently present in the upper row.
     */
    private List<CardId> buildings;

    /**
     * Event cards currently present in the upper row.
     */
    private List<CardId> events;

    /**
     * Character cards currently present in the upper row.
     */
    private List<CardId> characters;

    /**
     * Creates a new virtual upper row.
     * <p>
     * The provided lists are copied into new {@link ArrayList} instances.
     *
     * @param buildings the building cards in the upper row
     * @param events the event cards in the upper row
     * @param characters the character cards in the upper row
     */
    public VirtualUpperRow(List<CardId> buildings, List<CardId> events, List<CardId> characters) {
        this.buildings = new ArrayList<>(buildings);
        this.events = new ArrayList<>(events);
        this.characters = new ArrayList<>(characters);
    }

    // Getter
    /**
     * Returns the building cards in the upper row.
     *
     * @return the list of building cards
     */
    public List<CardId> getBuildings() {
        return buildings;
    }

    /**
     * Returns the event cards in the upper row.
     *
     * @return the list of event cards
     */
    public List<CardId> getEvents() {
        return events;
    }

    /**
     * Returns the character cards in the upper row.
     *
     * @return the list of character cards
     */
    public List<CardId> getCharacters() {
        return characters;
    }

    // Setter
    /**
     * Sets the building cards in the upper row.
     *
     * @param buildings the new list of building cards
     */
    public void setBuildings(List<CardId> buildings) {
        this.buildings = buildings;
    }

    /**
     * Sets the event cards in the upper row.
     *
     * @param events the new list of event cards
     */
    public void setEvents(List<CardId> events) {
        this.events = events;
    }

    /**
     * Sets the character cards in the upper row.
     *
     * @param characters the new list of character cards
     */
    public void setCharacters(List<CardId> characters) {
        this.characters = characters;
    }

    /**
     * Removes the given card from the upper row.
     * <p>
     * The method searches the card first among buildings, then among events,
     * and finally among characters.
     *
     * @param cardId the card identifier to remove
     * @return {@code true} if the card was found and removed, {@code false} otherwise
     */
    public boolean removeCard(CardId cardId) {
        if (cardId == null) return false;

        if (buildings != null && buildings.remove(cardId)) {
            return true;
        }

        if (events != null && events.remove(cardId)) {
            return true;
        }

        if (characters != null && characters.remove(cardId)) {
            return true;
        }

        return false;
    }
}