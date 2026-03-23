package it.polimi.ingsw.am38.board.cardOnBoard;
<<<<<<< HEAD
=======
import it.polimi.ingsw.am38.board.deck.Deck;
import it.polimi.ingsw.am38.card.buildings.Building;
>>>>>>> ScoringTableBranch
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
        return this.characterCards;
    }

    public List<Event> getEvents(){
        return this.eventCards;
    }

    public List<Building> getBuildings(){
        return this.buildingCards;
    }

    public void addCard(Character character){
        this.characterCards.add(character);
    }

    public void addCard(Event event){
        this.eventCards.add(event);
    }

    public void addCard(Building building){
        this.buildingCards.add(building);
    }

    public void addBuilding(Building building){
        this.buildingCards.add(building);
    }
}
