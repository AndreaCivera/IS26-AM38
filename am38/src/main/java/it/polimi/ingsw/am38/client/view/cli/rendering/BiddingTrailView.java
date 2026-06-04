package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingTrail;

import java.util.ArrayList;
import java.util.List;

public class BiddingTrailView {

    public static void print(VirtualBiddingTrail virtualBiddingTrail) {

        List<VirtualBiddingCell> biddCells = virtualBiddingTrail.getBiddingCells();
        List<String[]> data = new ArrayList<>(biddCells.size());

        for (VirtualBiddingCell biddingCell : biddCells) {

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