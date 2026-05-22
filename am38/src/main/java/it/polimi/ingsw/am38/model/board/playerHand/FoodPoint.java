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
        foodValue += foodPoint.getValue();
    }
}
