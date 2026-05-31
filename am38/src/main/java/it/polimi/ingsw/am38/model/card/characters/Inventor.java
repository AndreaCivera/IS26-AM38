package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.Map;

public class Inventor extends Characters {
    private final Invention inventionSymbol;

    public Inventor(Integer era, Invention inventionSymbol, CardId cardId) {
        super(era, cardId);
        this.inventionSymbol = inventionSymbol;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getModifierTable().put(ModifierKey.ISINVENTOR, true);

        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementInventions(inventionSymbol);
    }
}
