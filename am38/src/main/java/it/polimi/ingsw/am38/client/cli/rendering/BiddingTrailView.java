package it.polimi.ingsw.am38.client.cli.rendering;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingCell;
import it.polimi.ingsw.am38.client.cli.rendering.BoxUtils;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingTrail;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingCellDTO;

import java.util.ArrayList;
import java.util.List;

public class BiddingTrailView {

    public void print(VirtualBiddingTrail virtualBiddingTrail) {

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
