package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;

/**
 * Represents an action associated with a position on the bidding trail.
 * <p>
 * An {@code Action} can describe either:
 * </p>
 * <ul>
 *     <li>the number of cards that a player may take from the upper and bottom rows;</li>
 *     <li>the amount of food points gained by choosing a specific position.</li>
 * </ul>
 *
 * <p>
 * Each action is identified by a {@code position}, which represents its location
 * on the bidding trail.
 * </p>
 */
public class Action {

    /**
     * The position of this action on the bidding trail.
     */
    private final Integer position;

    /**
     * The number of cards that can be taken from the upper row.
     */
    private final Integer numOfCardsFromUpperRow;

    /**
     * The number of cards that can be taken from the bottom row.
     */
    private final Integer numOfCardsFromBottomRow;

    /**
     * The amount of food points gained by this action.
     */
    private final FoodPoint foodGains;

    /**
     * Creates an action that allows the player to take cards from the board rows.
     * <p>
     * The created action does not grant food points, so {@code foodGains}
     * is initialized to {@code 0}.
     * </p>
     *
     * @param position the position of the action on the bidding trail
     * @param numOfCardsFromBottomRow the number of cards that can be taken from the bottom row
     * @param numOfCardsFromUpperRow the number of cards that can be taken from the upper row
     */
    public Action(Integer position, Integer numOfCardsFromBottomRow, Integer numOfCardsFromUpperRow) {
        this.position = position;
        this.numOfCardsFromBottomRow = numOfCardsFromBottomRow;
        this.numOfCardsFromUpperRow = numOfCardsFromUpperRow;
        this.foodGains = new FoodPoint(0);
    }

    /**
     * Creates an action that grants food points.
     * <p>
     * The created action does not allow the player to take cards from the board rows,
     * so both {@code numOfCardsFromBottomRow} and {@code numOfCardsFromUpperRow}
     * are initialized to {@code 0}.
     * </p>
     *
     * @param position the position of the action on the bidding trail
     * @param foodGains the number of food points gained by this action
     */
    public Action(Integer position, Integer foodGains) {
        this.position = position;
        this.numOfCardsFromBottomRow = 0;
        this.numOfCardsFromUpperRow = 0;
        this.foodGains = new FoodPoint(foodGains);
    }

    /**
     * Returns the number of cards that can be taken from the upper row.
     *
     * @return the number of cards available from the upper row
     */
    public Integer getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRow;
    }

    /**
     * Returns the number of cards that can be taken from the bottom row.
     *
     * @return the number of cards available from the bottom row
     */
    public Integer getNumOfCardsFromBottomRow() {
        return numOfCardsFromBottomRow;
    }

    /**
     * Returns the food points gained by this action.
     *
     * @return the food points gained
     */
    public FoodPoint getFoodGains() {
        return foodGains;
    }

    /**
     * Returns the position of this action on the bidding trail.
     *
     * @return the position of the action
     */
    public Integer getPosition() {
        return position;
    }
}