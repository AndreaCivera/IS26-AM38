package it.polimi.ingsw.am38.client.view.cli.rendering;

import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualCardOnBoard;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualUpperRow;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.List;


public class ViewUpperRow {

    public static void print(VirtualCardOnBoard virtualCardOnBoard){

        VirtualUpperRow row = virtualCardOnBoard.getVirtualUpperRow();

        List<String> texts = new ArrayList<>();

        for (CardId card : row.getEvents()) {
            texts.add(CardDescriptionCatalog.getDescription(card));
        }
        for (CardId card : row.getCharacters()) {
            texts.add(CardDescriptionCatalog.getDescription(card));
        }
        for (CardId card : row.getBuildings()) {
            texts.add(CardDescriptionCatalog.getDescription(card));
        }

        // Trova lunghezza massima
        int maxLen = texts.stream()
                .mapToInt(String::length)
                .max()
                .orElse(0);

        // Costruisci data allineato
        List<String[]> data = new ArrayList<>();

        for (String text : texts) {
            data.add(new String[]{padRight(text, maxLen)});
        }

        BoxUtils.printHorizontalBoxes(data);
    }

    private static String padRight(String text, int length) {
        return String.format("%-" + length + "s", text);
    }
}
