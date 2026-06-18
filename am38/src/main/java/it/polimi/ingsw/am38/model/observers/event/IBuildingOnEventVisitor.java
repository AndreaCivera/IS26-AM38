package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnShamanicRitual;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnStarvation;

/**
 * Visitor interface used to register buildings as listeners for event effects.
 * <p>
 * Each method receives a specific building type that reacts to an event and
 * adds it as a listener to the corresponding event handling logic.
 * </p>
 */
public interface IBuildingOnEventVisitor {
    /**
     * Adds a building that reacts to shamanic ritual events as a listener.
     *
     * @param buildingOnShamanicRitual the building listener for shamanic ritual events
     */
    void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual);

    /**
     * Adds a building that reacts to hunting events as a listener.
     *
     * @param buildingOnHunting the building listener for hunting events
     */
    void addBuildingAsListener(BuildingOnHunting buildingOnHunting);

    /**
     * Adds a building that reacts to starvation events as a listener.
     *
     * @param buildingOnStarvation the building listener for starvation events
     */
    void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation);

    /**
     * Adds a building that reacts to cave painting events as a listener.
     *
     * @param buildingOnCavePainting the building listener for cave painting events
     */
    void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting);
}