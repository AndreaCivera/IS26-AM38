package it.polimi.ingsw.am38.card.buildings;


import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.Card;

public class Building extends Card {
    private PlayerHand owner;
    private PrestigePoint prestigePointBonus;

    private FoodPoint requiredFood;

    private static BuildingBuilder();
    


    public PlayerHand getOwner() {
        return owner;
    }

    public void setOwner(PlayerHand owner) {
        this.owner = owner;
    }

        public void apply (){

    }

}
