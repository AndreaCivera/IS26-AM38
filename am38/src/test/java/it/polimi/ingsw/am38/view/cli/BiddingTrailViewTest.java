package it.polimi.ingsw.am38.view.cli;

import it.polimi.ingsw.am38.DTO.BiddingCellDTO;
import it.polimi.ingsw.am38.DTO.DTOMapper;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.client.view.cli.rendering.BoxUtils;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

class BiddingTrailViewTest {

    @Test
    void print() {

        BiddingTrail biddingTrail = new BiddingTrail();

        biddingTrail.init(new GameConfiguration(3, BigInteger.ONE,"game1",  null));

        List<BiddingCellDTO> biddingCellDTOList = DTOMapper.getDTO(biddingTrail).biddingCells();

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