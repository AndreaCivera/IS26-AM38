package it.polimi.ingsw.am38.model.board.cardOnBoard;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.ArrayList;
import java.util.List;

public class BottomRow{

    private List<Characters> charactersCards;
    private List<Event> eventCards;
    private List<Building> buildingCards;

    public BottomRow(){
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

    public void addCard(Characters drawnCard){
        charactersCards.add(drawnCard);
    }

    public void addCard(Event drawnCard){
        eventCards.add(drawnCard);
    }

    public void addCard(Building drawnCard){
        buildingCards.add(drawnCard);
    }
}
