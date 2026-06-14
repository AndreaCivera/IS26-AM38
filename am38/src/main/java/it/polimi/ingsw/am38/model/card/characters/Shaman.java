package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Shaman character card.
 * <p>
 * When drawn, this card increases the Shaman counter and adds religion stars
 * to the player's modifier table.
 */
public class Shaman extends Characters {
    private final int religionStar;

    /**
     * Creates a new Shaman character card.
     *
     * @param era the era in which the card belongs
     * @param religionStar the number of religion stars granted by this card
     * @param cardId the identifier of the card
     */
    public Shaman(Integer era, int religionStar, CardId cardId) {
        super(era, cardId);
        this.religionStar = religionStar;
    }

    /**
     * Applies the Shaman effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose scoring and modifier tables are updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();
        ModifierTable modifierTable = playerHand.getModifierTable();

        scoringTable.incrementCharacters(CharacterType.SHAMAN);

        Integer currentStars = modifierTable.get(ModifierKey.SHAMANSTARS);
        modifierTable.put(ModifierKey.SHAMANSTARS, currentStars + religionStar);
    }
}
