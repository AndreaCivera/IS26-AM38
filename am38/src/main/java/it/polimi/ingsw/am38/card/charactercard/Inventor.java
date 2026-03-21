package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.ScoringTable;

import java.util.Map;

public class Inventor extends CharacterCard {
    private final String inventionSymbol;

    public Inventor(Integer era, String inventionSymbol) {
        super(era);
        this.inventionSymbol = inventionSymbol;
    }

    public String getInventionSymbol() {
        return inventionSymbol;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementInventions(inventionSymbol);
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Character", "Inventor");
        attributes.put("inventionSymbol",inventionSymbol);

        return attributes;
    }
}
