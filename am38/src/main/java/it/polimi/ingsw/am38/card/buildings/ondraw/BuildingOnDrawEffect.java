package it.polimi.ingsw.am38.card.buildings.ondraw;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.ondraw.IBuildingOnPlayVisitor;

public class BuildingOnDrawEffect extends Building {
    public BuildingOnDrawEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood) {
        super(era, prestigePointBonus, effectName, requiredFood);
    }

    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener((BuildingOnDrawEffect) this);
    }
}
