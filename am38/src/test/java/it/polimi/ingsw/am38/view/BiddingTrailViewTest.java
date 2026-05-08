package it.polimi.ingsw.am38.view;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.client.view.cli.rendering.BoxUtils;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingCellDTO;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class BiddingTrailViewTest {

    @Test
    void print() {

        BiddingTrail biddingTrail = new BiddingTrail();

        biddingTrail.init(new GameConfiguration(3,1,"game1"));

        List<BiddingCellDTO> biddingCellDTOList = biddingTrail.toDTO(new DTOVisitor()).biddingCells();

        List<String[]> data = new ArrayList<>();

        for(BiddingCellDTO biddingCellDTO : biddingCellDTOList){
            data.add(new String[]{
                    "Totem: " + biddingCellDTO.totem(),
                    "FoodGains: " + biddingCellDTO.foodGains(),
                    "NumCardFromUpper: " + biddingCellDTO.numOfCardsFromUpperRow(),
                    "NumCardFromBottom: " + biddingCellDTO.numOfCardFromBottomRow()

            });
        }

        BoxUtils.printHorizontalBoxes(data);



    }
}