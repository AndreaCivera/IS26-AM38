package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;


import java.util.List;
import java.util.Optional;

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

    public void removeTotem(VirtualTotem totem) {
        for (VirtualBiddingCell cell : getBiddingCells()) {
            if (totem.equals(cell.getTotem())) {
                cell.setTotem(null);
            }
        }
    }

    /**
     * Returns the bidding cell that contains the given model {@link it.polimi.ingsw.am38.model.board.playerHand.Totem}.
     * <p>
     * The method searches the trail for a non-null virtual totem that compares equal
     * to the provided model totem and returns the corresponding cell. If the totem
     * is not present an IllegalStateException is thrown.
     *
     * @param totem the model totem to look for
     * @return the bidding cell containing the totem
     * @throws IllegalArgumentException if {@code totem} is null
     * @throws IllegalStateException    if the bidding cells are not initialized or the totem is not on the trail
     */
    public Optional<VirtualBiddingCell> getCellForTotem(Totem totem) {
        if (totem == null) {
            throw new IllegalArgumentException("Totem cannot be null");
        }

        if (biddingCells == null) {
            throw new IllegalStateException("Bidding cells not initialized");
        }

        return biddingCells.stream()
                .filter(cell -> cell.getTotem() != null)
                .filter(cell -> cell.getTotem().compare(totem))
                .findFirst();
    }

    public VirtualBiddingCell getExtraTurnCell(Totem totem){
        return new VirtualBiddingCell(-1, 1, 0, 0, new VirtualTotem(totem.getColor(), totem.getPlayerName()));
    }

    public Integer getCellForVirtualTotem(VirtualTotem totem) {
        if (totem == null) {
            throw new IllegalArgumentException("Totem cannot be null");
        }

        if (biddingCells == null) {
            throw new IllegalStateException("Bidding cells not initialized");
        }

        for (int i = 0; i < biddingCells.size(); i++) {
            VirtualBiddingCell cell = biddingCells.get(i);

            if (cell.getTotem() != null && cell.getTotem().equals(totem)) {
                return i;
            }
        }

        throw new IllegalStateException("Totem is not on the bidding trail");
    }
}