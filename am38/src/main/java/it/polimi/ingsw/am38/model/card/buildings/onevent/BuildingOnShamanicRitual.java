package it.polimi.ingsw.am38.model.card.buildings.onevent;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

public class BuildingOnShamanicRitual extends BuildingOnEventEffect {
    public BuildingOnShamanicRitual(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, prestigePointBonus, effectName, requiredFood, cardId);
    }

    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener(this);
    }

    @Override
    public void addAsEffectListener(IBuildingOnEventVisitor observer) {
        observer.addBuildingAsListener(this);
    }


    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard(this);
    }
}
