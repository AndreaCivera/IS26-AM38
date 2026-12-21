package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a single cell of the bidding trail.
 * <p>
 * Each {@code BiddingCell} is associated with an {@link Action}, which defines
 * the effect of choosing that cell, such as gaining food points or selecting
 * cards from the board rows.
 * </p>
 *
 * <p>
 * A bidding cell may contain a {@link Totem}, representing the player who has
 * chosen that position. If no totem is placed on the cell, the cell is considered
 * free.
 * </p>
 */
public class BiddingCell {

    /**
     * The action associated with this bidding cell.
     */
    private final Action action;

    /**
     * The totem currently placed on this cell.
     * <p>
     * If this value is {@code null}, the cell is free.
     * </p>
     */
    private Totem totem;

    /**
     * Creates a new bidding cell associated with the specified action.
     * <p>
     * The cell is initially empty, so no totem is placed on it.
     * </p>
     *
     * @param action the action associated with this bidding cell
     */
    public BiddingCell(Action action) {
        this.action = action;
        this.totem = null;
    }

    /**
     * Returns the action associated with this bidding cell.
     *
     * @return the action of this cell
     */
    public Action getAction() {
        return action;
    }

    /**
     * Returns the totem currently placed on this bidding cell.
     *
     * @return the totem placed on this cell, or {@code null} if the cell is free
     */
    public Totem getTotem() {
        return totem;
    }

    /**
     * Places the specified totem on this bidding cell.
     * <p>
     * This method assigns the given {@link Totem} to the cell, marking it as
     * occupied. It does not check whether the cell is already occupied.
     * </p>
     *
     * @param totem the totem to place on this cell
     */
    public void placeTotem(Totem totem) {
        this.totem = totem;
    }

    /**
     * Checks whether this bidding cell is free.
     * <p>
     * A cell is considered free if no totem is currently placed on it.
     * </p>
     *
     * @return {@code true} if the cell does not contain a totem,
     *         {@code false} otherwise
     */
    public boolean isFree() {
        return this.totem == null;
    }

    /**
     * Removes the totem currently placed on this bidding cell.
     * <p>
     * After this method is called, the cell becomes free.
     * </p>
     *
     * <p>
     * This method is {@code protected} because clearing a bidding cell should
     * usually be controlled by the bidding trail or board logic rather than
     * exposed publicly.
     * </p>
     */
    protected void clear() {
        this.totem = null;
    }
}