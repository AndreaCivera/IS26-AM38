package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;

public interface IBuildingOnPlayVisitor {
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect);
    public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect);
    public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect);

    void extraCardBuildingEffect(Totem totem);
}
