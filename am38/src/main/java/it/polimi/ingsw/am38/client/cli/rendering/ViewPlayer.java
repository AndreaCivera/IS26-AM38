package it.polimi.ingsw.am38.client.cli.rendering;

import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualScoringTable;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ViewPlayer {

    public static void print(VirtualPlayerHand playerHand) {

        VirtualScoringTable scoringTable = playerHand.getScoringTable();

        Map<CharacterType, Integer> numOfCharacters = scoringTable.getNumOfCharactersMap();

        List<String[]> data = new ArrayList<>();

        for (Map.Entry<CharacterType, Integer> entry : numOfCharacters.entrySet()) {
            data.add(new String[]{entry.getKey() + " " + entry.getValue()});
        }

        BoxUtils.printHorizontalBoxes(data);



    }

}
