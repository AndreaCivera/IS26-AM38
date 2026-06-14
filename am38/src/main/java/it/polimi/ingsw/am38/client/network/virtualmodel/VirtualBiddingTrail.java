package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.List;

/**
 * Represents the virtual bidding trail of the game.
 * <p>
 * The bidding trail contains the ordered list of bidding cells used by players
 * to place their totems and determine card selection order and rewards.
 */
public class VirtualBiddingTrail {
    /**
     * List of bidding cells that compose the bidding trail.
     */
    public List<VirtualBiddingCell> biddingCells;

    /**
     * Creates a new virtual bidding trail with the given cells.
     *
     * @param biddingCells the list of bidding cells
     */
    public VirtualBiddingTrail(List<VirtualBiddingCell> biddingCells) {
        this.biddingCells = biddingCells;
    }


    /**
     * Returns the bidding cells of this trail.
     *
     * @return the list of bidding cells
     */
    public List<VirtualBiddingCell> getBiddingCells() {
        return biddingCells;
    }

    /**
     * Removes all totems from the bidding cells.
     * <p>
     * The cells themselves are kept, but their assigned totems are set to
     * {@code null}.
     */
    public void clearBiddingCells() {
        for (VirtualBiddingCell biddingCell : biddingCells) {
            biddingCell.setTotem(null);
        }
    }
}