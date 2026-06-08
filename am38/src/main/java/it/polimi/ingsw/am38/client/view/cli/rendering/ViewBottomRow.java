package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBottomRow;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;

/**
 * Utility class used to print the bottom row of cards in the CLI.
 * <p>
 * The bottom row is printed by grouping cards into events, characters and
 * buildings, while keeping a progressive card position across all groups.
 */
public final class ViewBottomRow {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private ViewBottomRow() {
        // Utility class
    }

    /**
     * Prints the bottom row of the given virtual card board.
     * <p>
     * Cards are printed in this order: events, characters and buildings.
     * The numbering starts from {@code 1} and continues across all printed
     * card groups.
     *
     * @param virtualCardOnBoard the virtual card board containing the bottom row
     */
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