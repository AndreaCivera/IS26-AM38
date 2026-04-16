package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;
import java.util.Map;

public abstract class Event extends Card {
    public Event(Integer era, CardId cardId) {
        super(era, cardId);
    }

    public abstract void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings);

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

    // Visitor per parsing degli eventi all'interno dell'event EventObserver
    public abstract List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor);

}
