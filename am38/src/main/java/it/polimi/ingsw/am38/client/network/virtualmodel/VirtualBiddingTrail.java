package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.List;

/**
 * Represents the virtual bidding trail of the game.
 *
 * <p>The bidding trail contains the ordered list of bidding cells used by players
 * to place their totems, determine card selection order and apply the rewards
 * associated with each cell.</p>
 */
public class VirtualBiddingTrail {

    /**
     * The list of bidding cells that compose the bidding trail.
     */
    public List<VirtualBiddingCell> biddingCells;

    /**
     * Creates a new virtual bidding trail with the specified cells.
     *
     * @param biddingCells the list of bidding cells that compose the trail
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
     *
     * <p>The cells themselves are preserved, but their assigned virtual totems are
     * set to {@code null}.</p>
     */
    public void clearBiddingCells() {
        for (VirtualBiddingCell biddingCell : biddingCells) {
            biddingCell.setTotem(null);
        }
    }

    /**
     * Removes the specified virtual totem from the bidding trail.
     *
     * <p>Every cell containing a virtual totem equal to the specified one is cleared.</p>
     *
     * @param totem the virtual totem to remove from the trail
     */
    public void removeTotem(VirtualTotem totem) {
        for (VirtualBiddingCell cell : getBiddingCells()) {
            if (totem.equals(cell.getTotem())) {
                cell.setTotem(null);
            }
        }
    }
}