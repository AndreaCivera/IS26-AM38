package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Artist character card.
 * <p>
 * When this card is drawn from the board, it increases the number of
 * Artist characters recorded in the player's scoring table.
 */
public class Artist extends Characters {

    /**
     * Creates a new Artist character card.
     *
     * @param era the era in which this card belongs
     * @param cardId the identifier of this card
     */
    public Artist(Integer era, CardId cardId) {
        super(era, cardId);
    }

    /**
     * Applies the Artist effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose scoring table must be updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.ARTIST);
    }
}
