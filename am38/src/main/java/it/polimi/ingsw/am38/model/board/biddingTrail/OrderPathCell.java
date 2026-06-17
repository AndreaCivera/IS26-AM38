package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a single cell of the order path.
 * <p>
 * Each {@code OrderPathCell} may grant a certain amount of {@link FoodPoint}s
 * and may contain a {@link Totem}. If no totem is currently placed on the cell,
 * the cell is considered free.
 * </p>
 *
 * <p>
 * Order path cells are used to determine the order of players and may provide
 * food gains depending on their position in the path.
 * </p>
 */
public class OrderPathCell {

    /**
     * The food points granted by this cell.
     */
    private final FoodPoint foodGains;

    /**
     * The totem currently placed on this cell.
     * <p>
     * If this value is {@code null}, the cell is free.
     * </p>
     */
    private Totem totem;

    /**
     * Creates a new order path cell with the specified food gains.
     * <p>
     * The cell is initially empty, so no totem is placed on it.
     * </p>
     *
     * @param foodGains the food points granted by this cell
     */
    public OrderPathCell(FoodPoint foodGains) {
        this.foodGains = foodGains;
        this.totem = null;
    }

    /**
     * Returns the food points granted by this cell.
     *
     * @return the food points associated with this cell
     */
    public FoodPoint getFoodGains() {
        return this.foodGains;
    }

    /**
     * Returns the totem currently placed on this cell.
     *
     * @return the totem placed on this cell, or {@code null} if the cell is free
     */
    public Totem getTotem() {
        return this.totem;
    }

    /**
     * Checks whether this order path cell is free.
     * <p>
     * A cell is considered free when no totem is placed on it.
     * </p>
     *
     * @return {@code true} if the cell does not contain a totem,
     *         {@code false} otherwise
     */
    public boolean isFree() {
        return totem == null;
    }

    /**
     * Places the specified totem on this order path cell.
     * <p>
     * A totem can be placed only if the cell is currently free. If the cell
     * already contains a totem, an exception is thrown.
     * </p>
     *
     * @param totem the totem to place on this cell
     *
     * @throws IllegalStateException if the cell is already occupied
     */
    public void placeTotem(Totem totem) {
        if (!isFree()) {
            throw new IllegalStateException("Order path cell is already occupied");
        }

        this.totem = totem;
    }

    /**
     * Removes the totem currently placed on this order path cell.
     * <p>
     * After this method is called, the cell becomes free again.
     * </p>
     */
    public void clear() {
        this.totem = null;
    }
}