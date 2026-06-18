package it.polimi.ingsw.am38.model.board.playerHand;

/**
 * Represents a quantity of prestige points.
 * <p>
 * This class extends {@link Currency} and stores a mutable prestige value.
 * Prestige points can be increased through the {@link #add(PrestigePoint)}
 * method.
 * </p>
 */
public class PrestigePoint extends Currency {

    /**
     * The current amount of prestige points.
     */
    private int prestigeValue;

    /**
     * Creates a new {@code PrestigePoint} instance with the specified value.
     *
     * @param prestigeValue the initial amount of prestige points
     */
    public PrestigePoint(int prestigeValue){
        this.prestigeValue = prestigeValue;
    }

    /**
     * Returns the current prestige point value.
     *
     * @return the prestige point value
     */
    @Override
    public int getValue() {
        return prestigeValue;
    }

    /**
     * Adds the value of another {@code PrestigePoint} object to this one.
     *
     * @param prestigePoint the prestige points to add
     */
    public void add(PrestigePoint prestigePoint) {
        prestigeValue += prestigePoint.getValue();
    };
}