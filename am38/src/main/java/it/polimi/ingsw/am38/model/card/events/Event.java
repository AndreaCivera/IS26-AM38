package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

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
