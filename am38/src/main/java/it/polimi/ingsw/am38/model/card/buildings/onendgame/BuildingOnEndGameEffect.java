package it.polimi.ingsw.am38.model.card.buildings.onendgame;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * A building that triggers its effect at end-game.
 * <p>
 * These buildings are registered as end-game listeners and apply their effects
 * after the game concludes to finalize prestige calculations.
 */
public class BuildingOnEndGameEffect extends Building {
    /**
     * Creates a new on-end-game building card.
     *
     * @param era the era this building belongs to
     * @param prestigePointBonus the prestige bonus granted at end-game
     * @param effectName the effect type
     * @param requiredFood the food cost to build
     * @param cardId the unique identifier
     */
    public BuildingOnEndGameEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, prestigePointBonus, effectName, requiredFood, cardId);
    }

    /**
     * Registers this building as a listener for end-game events.
     *
     * @param visitor the building play visitor
     */
    @Override
    public void addBuildingOnPlay(IBuildingOnPlayVisitor visitor) {
        visitor.addBuildingAsListener((BuildingOnEndGameEffect) this);
    }

}
