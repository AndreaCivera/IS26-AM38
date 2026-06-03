package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

public class ViewBottomRow {

    public static void print(VirtualCardOnBoard virtualCardOnBoard) {

        VirtualBottomRow row = virtualCardOnBoard.getVirtualBottomRow();

        int position = 1;

        position = printCards(position, "Events", row.getEvents());
        System.out.println();

        position = printCards(position, "Characters", row.getCharacters());
        System.out.println();

        printCards(position, "Buildings", row.getBuildings());
        System.out.println();
    }

    private static int printCards(int startPosition, String title, List<CardId> cards) {

        if (cards == null || cards.isEmpty()) {
            return startPosition;
        }

        System.out.println(title + ":");

        int position = startPosition;

        for (CardId card : cards) {
            System.out.printf("  %-3s %s%n",
                    "[" + position + "]",
                    CardDescriptionCatalog.getDescription(card));
            position++;
        }

        return position;
    }
}