package it.polimi.ingsw.am38.card.buildings.onevent;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.event.IBuildingOnEventVisitor;

public abstract class BuildingOnEventEffect extends Building {
    public BuildingOnEventEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood) {
        super(era, prestigePointBonus, effectName, requiredFood);
    }

    public abstract void addAsEffectListener(IBuildingOnEventVisitor observer);

}
