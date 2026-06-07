package it.polimi.ingsw.am38.model.card.buildings.ondraw;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * A building that triggers its effect when drawn (during player turns).
 * <p>
 * These buildings are registered as turn listeners and apply their effects
 * after a player draws a card.
 */
public class BuildingOnDrawEffect extends Building {
    /**
     * Creates a new on-draw building card.
     *
     * @param era the era this building belongs to
     * @param prestigePointBonus the prestige bonus granted at end-game
     * @param effectName the effect type
     * @param requiredFood the food cost to build
     * @param cardId the unique identifier
     */
    public BuildingOnDrawEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, prestigePointBonus, effectName, requiredFood,  cardId);
    }

    /**
     * Registers this building as a listener for draw events.
     *
     * @param visitor the building play visitor
     */
    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener((BuildingOnDrawEffect) this);
    }
}
