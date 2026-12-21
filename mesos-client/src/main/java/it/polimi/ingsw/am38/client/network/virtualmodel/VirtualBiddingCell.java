package it.polimi.ingsw.am38.client.network.virtualmodel;

/**
 * Represents a single cell of the virtual bidding trail.
 *
 * <p>Each cell stores its position, the number of cards that can be taken from
 * the upper and bottom rows, the amount of food gained from the cell and the
 * virtual totem currently placed on it, if any.</p>
 */
public class VirtualBiddingCell {

    private Integer position;

    private final Integer numOfCardsFromUpperRow;

    private final Integer numOfCardFromBottomRow;

    private final Integer foodGains;

    private VirtualTotem totem;

    /**
     * Creates a new virtual bidding cell.
     *
     * @param position the position of the cell on the bidding trail
     * @param numOfCardsFromUpperRow the number of cards that can be taken from the upper row
     * @param numOfCardFromBottomRow the number of cards that can be taken from the bottom row
     * @param foodGains the amount of food gained from this cell
     * @param totem the virtual totem currently placed on this cell, or {@code null} if the cell is empty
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

    /**
     * Returns the position of this cell on the bidding trail.
     *
     * @return the cell position
     */
    public Integer getPosition() {
        return position;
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
    public Integer getNumOfCardFromBottomRow() {
        return numOfCardFromBottomRow;
    }

    /**
     * Returns the amount of food gained by choosing this cell.
     *
     * @return the food gain value
     */
    public Integer getFoodGains() {
        return foodGains;
    }

    /**
     * Returns the virtual totem currently placed on this cell.
     *
     * @return the virtual totem on this cell, or {@code null} if the cell is empty
     */
    public VirtualTotem getTotem() {
        return totem;
    }

    /**
     * Sets the position of this cell on the bidding trail.
     *
     * @param position the new cell position
     */
    public void setPosition(Integer position) {
        this.position = position;
    }

    /**
     * Sets the virtual totem placed on this cell.
     *
     * @param totem the virtual totem to place on this cell, or {@code null} to make the cell empty
     */
    public void setTotem(VirtualTotem totem) {
        this.totem = totem;
    }
}