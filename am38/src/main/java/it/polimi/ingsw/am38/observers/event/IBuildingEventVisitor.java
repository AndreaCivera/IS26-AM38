package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.card.buildings.onevent.*;

public interface IBuildingEventVisitor {
    void activateBuilding(BuildingOnStarvation buildingOnStarvation);
    void activateBuilding(BuildingOnHunting buildingOnHunting);
    void activateBuilding(BuildingOnCavePainting buildingOnCavePainting);
    void activateBuilding(BuildingOnShamanicRitual buildingOnShamanicRitual);
}
