package it.polimi.ingsw.am38.model.board.playerHand;

public class PrestigePoint extends Currency {
    private int prestigeValue;

    public PrestigePoint(int prestigeValue){
        this.prestigeValue = prestigeValue;
    }

    @Override
    public int getValue() {
        return prestigeValue;
    }

    public void add(PrestigePoint prestigePoint) {
        prestigeValue += prestigePoint.getValue();
    };
}
