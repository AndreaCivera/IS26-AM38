package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.ScoringTable;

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
    public String showType() {
        return "Inventor";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementInventions(inventionSymbol);
    }
}
