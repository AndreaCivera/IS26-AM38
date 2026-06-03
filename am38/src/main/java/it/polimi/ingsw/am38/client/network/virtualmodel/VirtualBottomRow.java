
package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.List;

public class VirtualBottomRow {

    private List<CardId> buildings;
    private List<CardId> events;
    private List<CardId> characters;

    // Costruttore
    public VirtualBottomRow(List<CardId> buildings,
                            List<CardId> events,
                            List<CardId> characters) {
        this.buildings = new ArrayList<>(buildings);
        this.events = new ArrayList<>(events);
        this.characters = new ArrayList<>(characters);
    }

    // Getter
    public List<CardId> getBuildings() {
        return buildings;
    }

    public List<CardId> getEvents() {
        return events;
    }

    public List<CardId> getCharacters() {
        return characters;
    }

    // Setter
    public void setBuildings(List<CardId> buildings) {
        this.buildings = buildings;
    }

    public void setEvents(List<CardId> events) {
        this.events = events;
    }

    public void setCharacters(List<CardId> characters) {
        this.characters = characters;
    }

    public boolean removeCard(CardId cardId) {
        if (cardId == null) return false;

        // prova nelle buildings
        if (buildings != null && buildings.remove(cardId)) {
            return true;
        }

        // prova negli eventi
        if (events != null && events.remove(cardId)) {
            return true;
        }

        // prova nei characters
        if (characters != null && characters.remove(cardId)) {
            return true;
        }

        return false;
    }
}
