package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.observers.event.EventObserver;

import java.util.List;
import java.util.Map;

public abstract class Event extends Card {
    public Event(Integer era){
        super(era);
    }

    public abstract void apply(List<PlayerHand> players, List<Building> buildings);

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("CardType", "Event");

        return attributes;
    }

    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard((Event) this);
    }

    public abstract void applyWithObserver(EventObserver observer);

}
