package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;

public interface BuildingVisitor {
    void addBuildingAsListener(BuildingOnEventEffect buildingOnStarvation);
    void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect);
    void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect);
}
