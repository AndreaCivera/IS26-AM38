package it.polimi.ingsw.am38.board.cardOnBoard;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.card.events.Event;
import java.util.ArrayList;
import java.util.List;

public class BottomRow {
    private List<Character> characterCard;
    private List<Event> eventCards;
    private List<Building> buildingCards;

    public BottomRow(){
        this.characterCard = new ArrayList<>();
        this.eventCards = new ArrayList<>();
        this.buildingCards = new ArrayList<>();
    }

    public List<Character> getCharacters(){
        return this.characterCard;
    }

    public List<Event> getEvents(){
        return this.eventCards;
    }

    public List<Building> getBuildings(){
        return this.buildingCards;
    }

    public void addCard(Character drawnCard){
        characterCard.add(drawnCard);
    }

    public void addCard(Event drawnCard){
        eventCards.add(drawnCard);
    }

    public void addCard(Building drawnCard){
        buildingCards.add(drawnCard);
    }
}
