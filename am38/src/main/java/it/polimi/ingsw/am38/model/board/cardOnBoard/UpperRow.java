package it.polimi.ingsw.am38.model.board.cardOnBoard;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.ArrayList;
import java.util.List;

public class UpperRow {

    private List<Characters> charactersCards;
    private List<Event> eventCards;
    private List<Building> buildingCards;

    public UpperRow() {
        this.charactersCards = new ArrayList<>();
        this.eventCards = new ArrayList<>();
        this.buildingCards = new ArrayList<>();
    }

    public List<Characters> getCharacters(){
        return charactersCards;
    }

    public List<Event> getEvents(){
        return eventCards;
    }

    public List<Building> getBuildings(){
        return buildingCards;
    }

    public void addCard(Characters character){
        charactersCards.add(character);
    }

    public void addCard(Event event){
        eventCards.add(event);
    }

    public void addCard(Building building){
        buildingCards.add(building);
    }
}
