package it.polimi.ingsw.am38.card.buildings.onevent;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.utilities.CardId;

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
