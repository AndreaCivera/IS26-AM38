package it.polimi.ingsw.am38.model.card.buildings.ondraw;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

public class BuildingOnDrawEffect extends Building {
    public BuildingOnDrawEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, prestigePointBonus, effectName, requiredFood,  cardId);
    }

    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener((BuildingOnDrawEffect) this);
    }
}
