package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;

public interface IBuildingOnPlayVisitor {
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect);
    public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect);
    public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect);

}
