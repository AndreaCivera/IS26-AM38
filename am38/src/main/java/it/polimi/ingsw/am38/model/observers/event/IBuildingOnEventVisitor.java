package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnShamanicRitual;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnStarvation;

public interface IBuildingOnEventVisitor {
    void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual);
    void addBuildingAsListener(BuildingOnHunting buildingOnHunting);
    void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation);
    void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting);
}
