package it.polimi.ingsw.am38.model.board.playerHand;

/**
 * Represents a quantity of food points.
 * <p>
 * This class extends {@link Currency} and stores a mutable food value.
 * Food points can be increased or decreased through the {@link #add(FoodPoint)}
 * method, as long as the resulting value does not become negative.
 * </p>
 */
public class FoodPoint extends Currency {

    /**
     * The current amount of food points.
     */
    private int foodValue;

    /**
     * Creates a new {@code FoodPoint} instance with the specified value.
     *
     * @param foodValue the initial amount of food points
     */
    public FoodPoint(int foodValue) {
        this.foodValue = foodValue;
    }

    /**
     * Returns the current food point value.
     *
     * @return the food point value
     */
    @Override
    public int getValue() {
        return foodValue;
    }

    /**
     * Adds the value of another {@code FoodPoint} object to this one.
     * <p>
     * If the resulting value would be negative, an
     * {@link IllegalArgumentException} is thrown.
     * </p>
     *
     * @param foodPoint the food points to add
     * @throws IllegalArgumentException if the resulting food value would be negative
     */
    public void add(FoodPoint foodPoint) {
        int newValue = foodValue + foodPoint.getValue();
        if (newValue < 0) {
            throw new IllegalArgumentException("Food point value cannot be negative");
        }
        foodValue = newValue;
    }
}