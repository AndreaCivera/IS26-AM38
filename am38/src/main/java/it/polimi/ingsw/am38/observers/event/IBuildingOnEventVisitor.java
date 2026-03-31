package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.card.buildings.onevent.*;

public interface IBuildingOnEventVisitor {
    void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual);
    void addBuildingAsListener(BuildingOnHunting buildingOnHunting);
    void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation);
    void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting);
}
