package it.polimi.ingsw.am38.model.board.playerHand;

public class FoodPoint extends Currency {
    private int foodValue;

    public FoodPoint(int foodValue){
        this.foodValue = foodValue;
    }
    public int getValue(){
        return foodValue;
    }

    public void add(FoodPoint foodPoint) {
        int newValue = foodValue + foodPoint.getValue();
        if (newValue < 0) {
            throw new IllegalArgumentException("Food point value cannot be negative");
        }
        foodValue = newValue;
    }
}
