package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import java.util.Objects;

/**
 * Abstract base class for all card types in the game.
 * <p>
 * A card has an identifier and belongs to a specific era. Two cards are considered
 * equal if they have the same card ID and class type, regardless of their state.
 */
public abstract class Card{
    private final CardId cardId;
    private final int era;

    /**
     * Creates a new card.
     *
     * @param era the era this card belongs to
     * @param cardId the unique identifier of this card
     */
    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }

    /**
     * Returns the unique identifier of this card.
     *
     * @return the card ID
     */
    public CardId getCardId() {
        return cardId;
    }

    /**
     * Compares this card with another object for equality.
     * <p>
     * Two cards are equal if they are the same instance or if they have the same
     * class type and the same card ID.
     *
     * @param object the object to compare with
     * @return {@code true} if the cards are logically equal, {@code false} otherwise
     */
    public final boolean equals(Object object) {
        if(this == object) return true;
        if(object == null || getClass() != object.getClass()) return false;
        Card other = (Card) object;
        return Objects.equals(this.cardId, other.cardId);
    }

    /**
     * Computes the hash code for this card based on its class and card ID.
     *
     * @return the hash code value
     */
    @Override
    public final int hashCode() {
        return Objects.hash(CardId.class, this.cardId);
    }

    /**
     * Accepts a card parser visitor to process this card.
     *
     * @param visitor the visitor used to parse this card
     */
    public abstract void acceptCardParser(ICardVisitor visitor);

    /**
     * Returns the era this card belongs to.
     *
     * @return the era (as an integer)
     */
    public int getEra() {
        return era;
    }
}
