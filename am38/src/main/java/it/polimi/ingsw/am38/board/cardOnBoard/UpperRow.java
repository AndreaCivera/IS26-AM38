package it.polimi.ingsw.am38.board.cardOnBoard;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.card.events.Event;

import java.util.ArrayList;
import java.util.List;

public class UpperRow {

    private List<Character> characterCards;
    private List<Event> eventCards;
    private List<Building> buildingCards;

    public UpperRow() {
        this.characterCards = new ArrayList<>();
        this.eventCards = new ArrayList<>();
        this.buildingCards = new ArrayList<>();
    }

    public List<Character> getCharacters(){
        return characterCards;
    }

    public List<Event> getEvents(){
        return eventCards;
    }

    public List<Building> getBuildings(){
        return buildingCards;
    }

    public void addCard(Character character){
        characterCards.add(character);
    }

    public void addCard(Event event){
        eventCards.add(event);
    }

    public void addCard(Building building){
        buildingCards.add(building);
    }

    public void addBuilding(Building building){
        buildingCards.add(building);
    }

}
