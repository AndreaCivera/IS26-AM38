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

import java.util.Map;

public abstract class Building extends Card {
    private PlayerHand owner;
    private PrestigePoint prestigePointBonus;
    private FoodPoint requiredFood;

    private BuildingEffect effect;
    private BuildingEffectName effectName;

    private static BuildingBuilder buildingBuilder = new BuildingBuilder();

    public Building(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = prestigePointBonus;
        this.effect = buildingBuilder.createEventEffect(effectName);
        this.requiredFood = requiredFood;
        this.effectName = effectName;
    }

    public void onDraw(PlayerHand player, IBuildingOnPlayVisitor buildingVisitor) throws NotEnoughFoodException {
        int effectiveCost = requiredFood.getValue() - player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT);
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

    private void setOwner(PlayerHand owner) {
        this.owner = owner;
    }

    public void applyEffect(){
        effect.applyEffect(this.owner);
    }


    @Override
    public void acceptCardParser(ICardVisitor visitor){
        visitor.addCard(this);
    }

    public abstract void addBuildingOnPlay(IBuildingOnPlayVisitor visitor);

    @Override
    protected Map<String, Object> buildAttributesMap(){
        Map<String, Object> attributes = super.buildAttributesMap();
        attributes.put("CardType", "Building");
        attributes.put("PrestigePointBonus", prestigePointBonus.getValue());
        attributes.put("RequiredFood", requiredFood.getValue());
        attributes.put("EffectName", effectName);
        return attributes;
    }

    public FoodPoint getRequiredFood() {
        return requiredFood;
    }
}
