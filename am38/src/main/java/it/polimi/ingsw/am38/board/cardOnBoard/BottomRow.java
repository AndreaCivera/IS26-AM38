package it.polimi.ingsw.am38.board.cardOnBoard;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.IDTOObject;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;

import java.util.ArrayList;
import java.util.List;

public class BottomRow implements IDTOObject {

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


    @Override
    public void toDTO(DTOVisitor visitor) {
        List<Card> cards = new ArrayList<>();
        cards.addAll(charactersCards);
        cards.addAll(eventCards);
        cards.addAll(buildingCards);

        List<CardDTO> cardDTOS =
                cards.stream()
                        .map(card -> {
                            card.toDTO(visitor);
                            return (CardDTO) visitor.getResult();
                        })
                        .toList();

        visitor.setResult(cardDTOS);
    }
}
