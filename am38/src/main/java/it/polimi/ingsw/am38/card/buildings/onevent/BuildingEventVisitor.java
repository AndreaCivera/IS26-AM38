package it.polimi.ingsw.am38.card.buildings.onevent;

public interface BuildingEventVisitor {
    void addBuildingAsListener(BuildingOnHunting buildingOnHunting) ;
    void addBuildingAsListener(BuildingOnStarvation buildingOnStarvation) ;
    void addBuildingAsListener(BuildingOnShamanicRitual buildingOnShamanicRitual);
    void addBuildingAsListener(BuildingOnCavePainting buildingOnCavePainting);
}
