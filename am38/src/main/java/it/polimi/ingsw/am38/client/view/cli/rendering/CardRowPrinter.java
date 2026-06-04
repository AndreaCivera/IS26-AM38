package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

public final class CardRowPrinter {

    private CardRowPrinter() {
        // Utility class
    }

    // Returns the next available card position after printing the row.
    public static int printCards(int startPosition, String title, List<CardId> cards) {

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