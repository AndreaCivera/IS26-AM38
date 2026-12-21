package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualUpperRow;

/**
 * Provides rendering utilities for displaying the upper row of cards in the CLI.
 * <p>
 * The upper row is printed by grouping cards into events, characters and
 * buildings, while keeping a progressive card position across all groups.
 * </p>
 */
public class ViewUpperRow {

    /**
     * Prints the upper row of the given virtual card board.
     * <p>
     * Cards are printed in this order: events, characters and buildings.
     * The numbering starts from {@code 1} and continues across all printed
     * card groups.
     * </p>
     *
     * @param virtualCardOnBoard the virtual card board containing the upper row
     */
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