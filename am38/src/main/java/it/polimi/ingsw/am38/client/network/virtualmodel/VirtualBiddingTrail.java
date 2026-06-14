package it.polimi.ingsw.am38.client.network.virtualmodel;

import java.util.LinkedList;
import java.util.List;

/**
 * Utility methods related to the bidding trail (order calculation moved here from GameContext).
 */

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
     * Builds the totems order based on the current bidding cells.
     * <p>
     * The order is constructed by iterating over the bidding cells and
     * collecting non-null totems in cell order. If {@code exclude} is not null,
     * the given totem will be skipped.
     *
     * @param exclude a totem to exclude from the result, or {@code null}
     * @return a linked list containing the totems in the order defined by the trail
     */
    public LinkedList<VirtualTotem> getTotemsOrderFromTrail(VirtualTotem exclude) {
        LinkedList<VirtualTotem> order = new LinkedList<>();

        if (biddingCells == null || biddingCells.isEmpty()) {
            return order;
        }

        for (VirtualBiddingCell cell : biddingCells) {
            VirtualTotem t = cell.getTotem();
            if (t == null) continue;
            if (t.equals(exclude)) continue;
            boolean alreadyPresent = order.stream().anyMatch(existing -> existing.equals(t));
            if (!alreadyPresent) {
                order.add(t);
            }
        }

        return order;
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