package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualUpperRow;

public class ViewUpperRow {

    public static void print(VirtualCardOnBoard virtualCardOnBoard) {

        VirtualUpperRow row = virtualCardOnBoard.getVirtualUpperRow();

        int position = 1;

        position = CardRowPrinter.printCards(position, "Events", row.getEvents());
        System.out.println();

        position = CardRowPrinter.printCards(position, "Characters", row.getCharacters());
        System.out.println();

        CardRowPrinter.printCards(position, "Buildings", row.getBuildings());
        System.out.println();
        System.out.println();
    }
}