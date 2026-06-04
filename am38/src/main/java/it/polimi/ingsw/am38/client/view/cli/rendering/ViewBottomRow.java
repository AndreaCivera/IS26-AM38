package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;

public final class ViewBottomRow {

    private ViewBottomRow() {
        // Utility class
    }

    public static void print(VirtualCardOnBoard virtualCardOnBoard) {

        VirtualBottomRow row = virtualCardOnBoard.getVirtualBottomRow();

        int position = 1;

        position = CardRowPrinter.printCards(position, "Events", row.getEvents());
        System.out.println();

        position = CardRowPrinter.printCards(position, "Characters", row.getCharacters());
        System.out.println();

        CardRowPrinter.printCards(position, "Buildings", row.getBuildings());
        System.out.println();
    }
}