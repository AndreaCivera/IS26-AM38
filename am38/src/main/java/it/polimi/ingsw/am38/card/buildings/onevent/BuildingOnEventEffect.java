package it.polimi.ingsw.am38.card.buildings.onevent;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.event.IBuildingEventVisitor;
import it.polimi.ingsw.am38.observers.ondraw.IBuildingOnPlayVisitor;

public abstract class BuildingOnEventEffect extends Building {
    public BuildingOnEventEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood) {
        super(era, prestigePointBonus, effectName, requiredFood);
    }

    public abstract void addAsEffectListener(EventObserver observer);

    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener((BuildingOnEventEffect) this);
    }

    public abstract void selectBuildingOnEvent(IBuildingEventVisitor visitor);
}
