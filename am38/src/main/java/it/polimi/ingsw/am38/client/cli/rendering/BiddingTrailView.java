package it.polimi.ingsw.am38.client.cli.rendering;

import it.polimi.ingsw.am38.virtualview.DTO.BiddingCellDTO;

import java.util.ArrayList;
import java.util.List;

public class BiddingTrailView {

    public void print(List<BiddingCellDTO> biddingCellList){

        List<String[]> data = new ArrayList<>(biddingCellList.size());

        for(BiddingCellDTO biddingCell : biddingCellList){
            data.add(new String[]{"Totem: " + biddingCell.totem(),
                    "NumUpperCardToDraw: " + biddingCell.numOfCardsFromUpperRow(),
                    "NumBottomCardToDraw: " + biddingCell.numOfCardFromBottomRow()});
        }

        BoxUtils.printHorizontalBoxes(data);


    }



}
