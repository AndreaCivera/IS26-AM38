package it.polimi.ingsw.am38.model.card.buildings;


import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.model.card.buildings.utlis.BuildingBuilder;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.card.CardId;


/**
 * Abstract base class for all building cards.
 * <p>
 * A building is a special card that can be built by a player at a cost of food points
 * and grants prestige points at end-game or event-triggered effects.
 * Each building has an associated effect that is triggered based on context.
 * </p>
 */
public abstract class Building extends Card {

    /**
     * The player who owns this building.
     */
    private PlayerHand owner;

    /**
     * The prestige point bonus granted by this building.
     */
    private final PrestigePoint prestigePointBonus;

    /**
     * The food cost required to build this building.
     */
    private final FoodPoint requiredFood;

    /**
     * Returns the prestige point bonus granted by this building.
     *
     * @return the prestige point bonus
     */
    public PrestigePoint getPrestigePointBonus() {
        return prestigePointBonus;
    }

    /**
     * The effect applied by this building.
     */
    private final BuildingEffect effect;

    /**
     * The name identifying the effect applied by this building.
     */
    private final BuildingEffectName effectName;

    /**
     * Builder used to create building effects from their names.
     */
    private static final BuildingBuilder buildingBuilder = new BuildingBuilder();

    /**
     * Creates a new building card.
     *
     * @param era the era this building belongs to
     * @param prestigePointBonus the prestige points granted at end-game
     * @param effectName the type of effect this building provides
     * @param requiredFood the food cost required to build this building
     * @param cardId the unique identifier of this card
     */
    public Building(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = prestigePointBonus;
        this.effect = buildingBuilder.createEventEffect(effectName);
        this.requiredFood = requiredFood;
        this.effectName = effectName;
    }

    /**
     * Handles this building being drawn by a player.
     * <p>
     * The method applies the food cost after any builder discount, assigns the
     * building owner, adds this building's prestige bonus to the player's
     * end-game building bonus, and registers the building effect through the
     * provided visitor.
     * </p>
     *
     * @param player the player building this card
     * @param buildingVisitor the visitor used to register the building effect
     * @throws NotEnoughFoodException if the player lacks sufficient food after discount
     */
    public void onDraw(PlayerHand player, IBuildingOnPlayVisitor buildingVisitor) throws NotEnoughFoodException {
        int effectiveCost = requiredFood.getValue() + player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT);
        if (effectiveCost < 0){
            effectiveCost = 0;
        }
        player.getScoringTable().addFoodPoints(new FoodPoint((-1) * effectiveCost));
        setOwner(player);
        PrestigePoint point = player.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);
        point.add(prestigePointBonus);
        player.getModifierTable().put(ModifierKey.BONUSBUILDINGENDGAME, point);
        addBuildingOnPlay(buildingVisitor);
    }

    /**
     * Sets the building's owner.
     *
     * @param owner the player who owns this building
     */
    private void setOwner(PlayerHand owner) {
        this.owner = owner;
    }

    /**
     * Applies the effect of this building to its owner.
     */
    public void applyEffect(){
        effect.applyEffect(this.owner);
    }


    /**
     * Accepts a card parser visitor.
     *
     * @param visitor the visitor used to parse this card
     */
    @Override
    public void acceptCardParser(ICardVisitor visitor){
        visitor.addCard(this);
    }

    /**
     * Registers this building effect with the provided visitor.
     *
     * @param visitor the visitor to register with
     */
    public abstract void addBuildingOnPlay(IBuildingOnPlayVisitor visitor);

    /**
     * Returns the food cost required to build this building.
     *
     * @return the required food cost
     */
    public FoodPoint getRequiredFood() {
        return requiredFood;
    }
}