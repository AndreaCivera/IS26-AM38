package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.List;

public class ViewBottomRow {

    public static void print(VirtualCardOnBoard virtualCardOnBoard) {

        if (virtualCardOnBoard == null) {
            System.out.println("Bottom row not available.");
            return;
        }

        VirtualBottomRow row = virtualCardOnBoard.getVirtualBottomRow();

        if (row == null) {
            System.out.println("Bottom row not available.");
            return;
        }

        List<String[]> data = new ArrayList<>();

        int index = 1;

        for (CardId card : row.getEvents()) {
            data.add(new String[]{
                    "Position: " + index++,
                    "Type: Event",
                    "Id: " + card
            });
        }

        for (CardId card : row.getCharacters()) {
            data.add(new String[]{
                    "Position: " + index++,
                    "Type: Character",
                    "Id: " + card
            });
        }

        for (CardId card : row.getBuildings()) {
            data.add(new String[]{
                    "Position: " + index++,
                    "Type: Building",
                    "Id: " + card
            });
        }

        BoxUtils.printHorizontalBoxes(data);
    }
}