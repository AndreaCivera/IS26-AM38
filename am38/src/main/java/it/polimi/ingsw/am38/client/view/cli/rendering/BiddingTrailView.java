package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingTrail;

import java.util.ArrayList;
import java.util.List;

public class BiddingTrailView {

    public static void print(VirtualBiddingTrail virtualBiddingTrail) {

        List<VirtualBiddingCell> biddCells =  virtualBiddingTrail.getBiddingCells();

        List<String[]> data = new ArrayList<>(virtualBiddingTrail.getBiddingCells().size());

        for(VirtualBiddingCell biddingCell : biddCells){
            data.add(new String[]{"Totem: " + biddingCell.getTotem(),
                    "NumUpperCardToDraw: " + biddingCell.getNumOfCardsFromUpperRow(),
                    "NumBottomCardToDraw: " + biddingCell.getNumOfCardFromBottomRow()});
        }

        BoxUtils.printHorizontalBoxes(data);


    }



}
