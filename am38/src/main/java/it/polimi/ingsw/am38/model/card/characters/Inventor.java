package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Inventor character card.
 * <p>
 * When drawn, this card marks the player as an inventor and increases both
 * the Inventor counter and the number of inventions associated with the card.
 */
public class Inventor extends Characters {
    private final Invention inventionSymbol;

    /**
     * Creates a new Inventor character card.
     *
     * @param era the era in which the card belongs
     * @param inventionSymbol the invention associated with this card
     * @param cardId the identifier of the card
     */
    public Inventor(Integer era, Invention inventionSymbol, CardId cardId) {
        super(era, cardId);
        this.inventionSymbol = inventionSymbol;
    }

    /**
     * Applies the Inventor effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose modifier and scoring tables are updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getModifierTable().put(ModifierKey.ISINVENTOR, true);

        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.INVENTOR);
        scoringTable.incrementInventions(inventionSymbol);
    }
}
