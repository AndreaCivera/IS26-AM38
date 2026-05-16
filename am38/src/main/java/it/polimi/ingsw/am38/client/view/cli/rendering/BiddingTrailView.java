package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingTrail;

import java.util.ArrayList;
import java.util.List;

public class BiddingTrailView {

    public static void print(VirtualBiddingTrail virtualBiddingTrail) {

        List<VirtualBiddingCell> biddingCells =
                virtualBiddingTrail.getBiddingCells();

        List<String[]> data = new ArrayList<>(biddingCells.size());

        for (int i = 0; i < biddingCells.size(); i++) {

            VirtualBiddingCell biddingCell = biddingCells.get(i);

            data.add(new String[]{
                    "Position: " + (i + 1),
                    "Totem: " + biddingCell.getTotem(),
                    "NumUpperCardToDraw: "
                            + biddingCell.getNumOfCardsFromUpperRow(),
                    "NumBottomCardToDraw: "
                            + biddingCell.getNumOfCardFromBottomRow()
            });
        }

        BoxUtils.printHorizontalBoxes(data);
    }
}