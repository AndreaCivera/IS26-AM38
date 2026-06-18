package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.events.CavePainting;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.card.events.Starvation;

import java.util.List;
/**
 * Visitor interface used to select building effects that react to event cards.
 * <p>
 * Each method receives a specific event card type and returns the list of
 * building effects that must be applied for that event.
 * </p>
 */
public interface IBuildingEventParserVisitor {
    /**
     * Selects the building effects triggered by a shamanic ritual event.
     *
     * @param shamanicRitual the shamanic ritual event
     * @return the list of building effects triggered by the event
     */
    List<BuildingOnEventEffect> selectBuildingOnEvent(ShamanicRitual shamanicRitual);

    /**
     * Selects the building effects triggered by a cave painting event.
     *
     * @param cavePainting the cave painting event
     * @return the list of building effects triggered by the event
     */
    List<BuildingOnEventEffect> selectBuildingOnEvent(CavePainting cavePainting);

    /**
     * Selects the building effects triggered by a hunting event.
     *
     * @param hunting the hunting event
     * @return the list of building effects triggered by the event
     */
    List<BuildingOnEventEffect> selectBuildingOnEvent(Hunting hunting);

    /**
     * Selects the building effects triggered by a starvation event.
     *
     * @param starvation the starvation event
     * @return the list of building effects triggered by the event
     */
    List<BuildingOnEventEffect> selectBuildingOnEvent(Starvation starvation);
}