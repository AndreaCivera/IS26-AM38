package it.polimi.ingsw.am38.model.card.buildings.onevent;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

public abstract class BuildingOnEventEffect extends Building {
    public BuildingOnEventEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId  cardId) {
        super(era, prestigePointBonus, effectName, requiredFood, cardId);
    }

    public abstract void addAsEffectListener(IBuildingOnEventVisitor observer);

}
