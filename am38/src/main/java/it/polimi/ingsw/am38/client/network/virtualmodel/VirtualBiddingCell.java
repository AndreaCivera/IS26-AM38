package it.polimi.ingsw.am38.client.network.virtualmodel;

/**
 * Represents a single cell of the virtual bidding trail.
 * <p>
 * Each cell stores its position, the number of cards that can be taken from
 * the upper and bottom rows, the amount of food gained from the cell, and the
 * totem currently placed on it, if any.
 */
public class VirtualBiddingCell {
    /**
     * Position of the cell on the bidding trail.
     */
    private Integer position;

    /**
     * Number of cards that can be taken from the upper row.
     */
    private final Integer numOfCardsFromUpperRow;

    /**
     * Number of cards that can be taken from the bottom row.
     */
    private final Integer numOfCardFromBottomRow;

    /**
     * Amount of food gained by choosing this cell.
     */
    private final Integer foodGains;

    /**
     * Totem currently placed on this cell.
     */
    private VirtualTotem totem;

    /**
     * Creates a new virtual bidding cell.
     *
     * @param position the position of the cell on the bidding trail
     * @param numOfCardsFromUpperRow the number of cards that can be taken from the upper row
     * @param numOfCardFromBottomRow the number of cards that can be taken from the bottom row
     * @param foodGains the amount of food gained from this cell
     * @param totem the totem currently placed on this cell
     */
    public VirtualBiddingCell(Integer position,
                              Integer numOfCardsFromUpperRow,
                              Integer numOfCardFromBottomRow,
                              Integer foodGains,
                              VirtualTotem totem) {
        this.position = position;
        this.numOfCardsFromUpperRow = numOfCardsFromUpperRow;
        this.numOfCardFromBottomRow = numOfCardFromBottomRow;
        this.foodGains = foodGains;
        this.totem = totem;
    }

    // Getter
    /**
     * Returns the position of this cell.
     *
     * @return the cell position
     */
    public Integer getPosition() {
        return position;
    }

    /**
     * Returns the number of cards that can be taken from the upper row.
     *
     * @return the number of cards from the upper row
     */
    public Integer getNumOfCardsFromUpperRow() {
        return numOfCardsFromUpperRow;
    }

    /**
     * Returns the number of cards that can be taken from the bottom row.
     *
     * @return the number of cards from the bottom row
     */
    public Integer getNumOfCardFromBottomRow() {
        return numOfCardFromBottomRow;
    }

    /**
     * Returns the amount of food gained from this cell.
     *
     * @return the food gain value
     */
    public Integer getFoodGains() {
        return foodGains;
    }

    /**
     * Returns the totem currently placed on this cell.
     *
     * @return the totem on this cell, or {@code null} if the cell is empty
     */
    public VirtualTotem getTotem() {
        return totem;
    }

    // Setter
    /**
     * Sets the position of this cell.
     *
     * @param position the new cell position
     */
    public void setPosition(Integer position) {
        this.position = position;
    }

    /**
     * Sets the totem placed on this cell.
     *
     * @param totem the totem to place on this cell
     */
    public void setTotem(VirtualTotem totem) {
        this.totem = totem;
    }
}