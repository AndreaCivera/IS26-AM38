package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class OrderPathCell {
    private FoodPoint foodGains;
    private Totem totem;

    public OrderPathCell(FoodPoint foodGains){
        this.foodGains = foodGains;
        this.totem = null;
    }

    public FoodPoint getFoodGains() {
        return this.foodGains;
    }

    public Totem getTotem() {
        return this.totem;
    }

    public boolean isFree(){
        return totem == null;
    }

    public void placeTotem(Totem totem) {
        if(!isFree()) throw new IllegalStateException("Order path cell is already occupied");
        this.totem = totem;
    }

    public void clear(){
        this.totem = null;
    }
}
