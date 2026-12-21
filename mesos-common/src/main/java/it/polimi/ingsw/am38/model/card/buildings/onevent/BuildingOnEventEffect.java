package it.polimi.ingsw.am38.model.card.buildings.onevent;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Abstract base class for buildings that trigger effects during events.
 * <p>
 * Event buildings are registered as event listeners and apply their effects
 * when specific game events, such as hunting, shamanic ritual, cave painting,
 * or starvation, occur.
 * </p>
 */
public abstract class BuildingOnEventEffect extends Building {
    /**
     * Creates a new event-triggered building card.
     *
     * @param era the era this building belongs to
     * @param prestigePointBonus the prestige bonus granted at end-game
     * @param effectName the effect type
     * @param requiredFood the food cost to build
     * @param cardId the unique identifier
     */
    public BuildingOnEventEffect(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId  cardId) {
        super(era, prestigePointBonus, effectName, requiredFood, cardId);
    }

    /**
     * Registers this building as a listener for event effects.
     *
     * @param observer the event visitor to register with
     */
    public abstract void addAsEffectListener(IBuildingOnEventVisitor observer);

}
