package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Base class for all character cards.
 * <p>
 * A character card is a special card that can be drawn from the board and
 * applies a specific effect to the player's hand and scoring state.
 */
public abstract class Characters extends Card {

    /**
     * Creates a new character card.
     *
     * @param era the era in which the card belongs
     * @param cardId the identifier of the card
     */
    public Characters(Integer era, CardId cardId) {
        super(era, cardId);
    }

    /**
     * Applies the effect of this character card when it is drawn from the board.
     *
     * @param playerHand the player's hand to update
     */
    public abstract void onDrawFromCardOnBoard(PlayerHand playerHand);

    /**
     * Accepts the parser visitor and registers this card.
     *
     * @param visitor the visitor used to parse cards
     */
    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard(this);
    }
}


