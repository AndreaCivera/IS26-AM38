package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;

public class Action {
    private Integer position;
    private Integer numOfCardsFromUpperRow;
    private Integer numOfCardsFromBottomRow;
    private FoodPoint foodGains;

    public Action(Integer position, Integer numOfCardsFromBottomRow, Integer numOfCardsFromUpperRow) {
        this.position = position;
        this.numOfCardsFromBottomRow = numOfCardsFromBottomRow;
        this.numOfCardsFromUpperRow = numOfCardsFromUpperRow;
        this.foodGains = new FoodPoint(0);
    }

    public Action(Integer position, Integer foodGains) {
        this.position = position;
        this.numOfCardsFromBottomRow = 0;
        this.numOfCardsFromUpperRow = 0;
        this.foodGains = new FoodPoint(foodGains);
    }

    public Integer getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRow;
    }

    public Integer getNumOfCardsFromBottomRow() {
        return numOfCardsFromBottomRow;
    }

    public FoodPoint getFoodGains() {
        return foodGains;
    }

    public Integer getPosition() { return position; }
}
