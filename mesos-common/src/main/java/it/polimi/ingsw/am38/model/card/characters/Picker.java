package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Picker character card.
 * <p>
 * When drawn, this card increases the number of Picker characters recorded in
 * the player's scoring table.
 */
public class Picker extends Characters {

    /**
     * Creates a new Picker character card.
     *
     * @param era the era in which the card belongs
     * @param cardId the identifier of the card
     */
    public Picker(Integer era, CardId cardId) {
        super(era, cardId);
    }

    /**
     * Applies the Picker effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose scoring table is updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.PICKER);
    }
}
