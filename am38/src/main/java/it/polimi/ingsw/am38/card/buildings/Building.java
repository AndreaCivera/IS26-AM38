package it.polimi.ingsw.am38.card.buildings;


import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;

public abstract class Building extends Card {
    private PlayerHand owner;
    private PrestigePoint prestigePointBonus;
    private FoodPoint requiredFood;

    private BuildingEffect effect;

    private static BuildingBuilder buildingBuilder = new BuildingBuilder();

    public Building(Integer era, PrestigePoint prestigePointBonus, BuildingEffectName effectName, FoodPoint requiredFood) {
        super(era);
        this.prestigePointBonus = prestigePointBonus;
        this.effect = buildingBuilder.createEventEffect(effectName);
        this.requiredFood = requiredFood;
    }

    public void onDraw(PlayerHand player, IBuildingOnPlayVisitor buildingVisitor) throws NotEnoughFoodException {
        if(player.getScoringTable().getFoodPoints().getValue() >= this.requiredFood.getValue()){
            player.getScoringTable().addFoodPoints(requiredFood);
            setOwner(player);
            PrestigePoint point = player.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);
            point.add(prestigePointBonus);
            player.getModifierTable().put(ModifierKey.BONUSBUILDINGENDGAME, point);
            addBuildingOnPlay(buildingVisitor);
        }
        else throw new NotEnoughFoodException("Scemo non c'è abbastanza pecunia");
    }

    private void setOwner(PlayerHand owner) {
        this.owner = owner;
    }

    public void applyEffect(){
        effect.applyEffect(this.owner);
    }


    @Override
    public String getAttributes(){
        //TODO

        return "Da Fare";
    }

    @Override
    public void acceptCardParser(ICardVisitor visitor){
        visitor.addCard(this);
    }

    public abstract void addBuildingOnPlay(IBuildingOnPlayVisitor visitor);
}
