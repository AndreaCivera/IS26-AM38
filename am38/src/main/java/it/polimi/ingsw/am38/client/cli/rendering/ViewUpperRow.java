package it.polimi.ingsw.am38.client.cli.rendering;

import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.util.ArrayList;
import java.util.List;

public class ViewUpperRow {

    public static void print(List<CardDTO> upperCards){


        List<String[]> data = new ArrayList<>();

        for(CardDTO card : upperCards){
            data.add(new String[]{"Id: " + card.cardId()});
        }

        BoxUtils.printHorizontalBoxes(data);


    }

}
