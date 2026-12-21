package it.polimi.ingsw.am38.model.card.buildings.onevent;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * A building that triggers its effect during the Shamanic Ritual event.
 */
public class BuildingOnShamanicRitual extends BuildingOnEventEffect {
    /**
     * Creates a new Shamanic Ritual event building card.
     *
     * @param era the era this building belongs to
     * @param prestigePointBonus the prestige bonus granted at end-game
     * @param effectName the effect type
     * @param requiredFood the food cost to build
     * @param cardId the unique identifier
     */
    public BuildingOnShamanicRitual(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, prestigePointBonus, effectName, requiredFood, cardId);
    }

    /**
     * Registers this building for play turn events.
     *
     * @param visitor the building play visitor
     */
    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener(this);
    }

    /**
     * Registers this building as a listener for shamanic ritual events.
     *
     * @param observer the event visitor
     */
    @Override
    public void addAsEffectListener(IBuildingOnEventVisitor observer) {
        observer.addBuildingAsListener(this);
    }


    /**
     * Accepts a card parser visitor.
     *
     * @param visitor the visitor used to parse this card
     */
    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard(this);
    }
}
