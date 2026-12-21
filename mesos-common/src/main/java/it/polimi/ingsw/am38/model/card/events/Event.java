package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

/**
 * Abstract base class for all event cards.
 * <p>
 * An event card triggers special effects that apply to all players or specific
 * buildings and can have cascading consequences on their hands and scoring state.
 * </p>
 */
public abstract class Event extends Card {

    /**
     * Creates a new event card.
     *
     * @param era the era in which the event belongs
     * @param cardId the identifier of the card
     */
    public Event(Integer era, CardId cardId) {
        super(era, cardId);
    }

    /**
     * Applies the effect of this event to all players and optionally affected buildings.
     *
     * @param players the list of players affected by the event
     * @param buildings the list of buildings that may be affected by the event, or {@code null}
     */
    public abstract void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings);

    /**
     * Accepts the parser visitor and registers this event.
     *
     * @param visitor the visitor used to parse cards
     */
    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard((Event) this);
    }

    /**
     * Selects buildings affected by this event through the provided visitor.
     *
     * @param visitor the building event parser visitor
     * @return a list of buildings affected by this event
     */
    public abstract List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor);

}
