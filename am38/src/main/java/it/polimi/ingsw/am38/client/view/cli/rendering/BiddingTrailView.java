package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingTrail;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides rendering utilities for displaying the bidding trail in the CLI.
 * <p>
 * This class converts the virtual bidding trail into a list of printable box
 * contents and delegates the actual box rendering to {@link BoxUtils}.
 * </p>
 */
public class BiddingTrailView {

    /**
     * Prints the given virtual bidding trail as a sequence of horizontal boxes.
     * <p>
     * Each bidding cell shows the player totem, if present, the number of cards
     * taken from the upper row, the number of cards taken from the bottom row,
     * and the cell letter.
     * </p>
     *
     * @param virtualBiddingTrail the virtual bidding trail to print
     */
    public static void print(VirtualBiddingTrail virtualBiddingTrail) {

        List<VirtualBiddingCell> bidCells = virtualBiddingTrail.getBiddingCells();
        List<String[]> data = new ArrayList<>(bidCells.size());

        for (VirtualBiddingCell biddingCell : bidCells) {

            if (biddingCell.getTotem() == null) {
                data.add(new String[]{
                        "Totem: Empty",
                        "Up: " + biddingCell.getNumOfCardsFromUpperRow(),
                        "Down: " + biddingCell.getNumOfCardFromBottomRow(),
                        "Cell: " + (char) ('A' + biddingCell.getPosition())
                });
            } else {
                data.add(new String[]{
                        "Totem: " + biddingCell.getTotem().getPlayerName(),
                        "Up: " + biddingCell.getNumOfCardsFromUpperRow(),
                        "Down: " + biddingCell.getNumOfCardFromBottomRow(),
                        "Cell: " + (char) ('A' + biddingCell.getPosition())
                });
            }
        }

        BoxUtils.printHorizontalBoxes(data);

        System.out.println();
    }
}