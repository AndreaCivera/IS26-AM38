package it.polimi.ingsw.am38.client.cli.rendering;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.util.ArrayList;
import java.util.List;

public class ViewUpperRow {

    public static void print(VirtualCardOnBoard virtualCardOnBoard){

        VirtualUpperRow row = virtualCardOnBoard.getVirtualUpperRow();

        List<String[]> data = new ArrayList<>();

        for(CardId card : row.getEvents()){
            data.add(new String[]{"Id: " + card });
        }
        for(CardId card : row.getCharacters()){
            data.add(new String[]{"Id: " + card });
        }
        for(CardId card : row.getBuildings()){
            data.add(new String[]{"Id: " + card });
        }

        BoxUtils.printHorizontalBoxes(data);


    }

}
