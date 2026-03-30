package it.polimi.ingsw.am38.card.buildings.onevent;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.event.IBuildingEventVisitor;

public class BuildingOnStarvation extends BuildingOnEventEffect {
    public BuildingOnStarvation(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood) {
        super(era, prestigePointBonus, effectName, requiredFood);
    }

    @Override
    public void addAsEffectListener(EventObserver observer) {
        observer.addBuildingAsListener((BuildingOnStarvation) this);
    }

    @Override
    public void selectBuildingOnEvent(IBuildingEventVisitor visitor) {
        visitor.activateBuilding(this);
    }
}
