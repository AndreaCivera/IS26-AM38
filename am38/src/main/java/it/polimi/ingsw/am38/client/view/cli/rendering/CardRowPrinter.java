package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

/**
 * Utility class used to print rows of cards in the CLI.
 * <p>
 * This class prints card descriptions with progressive numeric positions,
 * allowing multiple rows to be printed while keeping a continuous numbering.
 */
public final class CardRowPrinter {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private CardRowPrinter() {
        // Utility class
    }

    // Returns the next available card position after printing the row.
    /**
     * Prints a row of cards starting from the given position.
     * <p>
     * If the card list is {@code null} or empty, nothing is printed and the
     * original start position is returned.
     *
     * @param startPosition the first position number to assign to the printed cards
     * @param title the title printed before the card row
     * @param cards the list of card identifiers to print
     * @return the next available card position after printing the row
     */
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