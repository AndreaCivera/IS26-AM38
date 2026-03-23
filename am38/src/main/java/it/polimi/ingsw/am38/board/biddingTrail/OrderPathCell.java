package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;

public class OrderPathCell {
    private FoodPoint foodGains;

    public OrderPathCell(FoodPoint foodGains){
        this.foodGains = foodGains;
    }

    public FoodPoint getFoodGains() {
        return this.foodGains;
    }
}
