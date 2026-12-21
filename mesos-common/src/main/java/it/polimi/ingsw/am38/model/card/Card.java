package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import java.util.Objects;

/**
 * Represents a game card.
 * <p>
 * This abstract class contains the attributes shared by all cards: the card
 * identifier and the era. It provides logical equality based on the card
 * identifier and a visitor mechanism for card parsing.
 * </p>
 *
 * @see CardId
 * @see ICardVisitor
 */
public abstract class Card{
    /**
     * The unique identifier of this card.
     */
    private final CardId cardId;

    /**
     * The era this card belongs to.
     */
    private final int era;

    /**
     * Creates a card with the specified era and identifier.
     *
     * @param era the era this card belongs to
     * @param cardId the unique identifier of the card
     */
    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }

    /**
     * Returns the identifier of this card.
     *
     * @return the {@link CardId} associated with this card
     */
    public CardId getCardId() {
        return cardId;
    }

    /**
     * Compares this card with another object for logical equality.
     * <p>
     * Two cards are considered equal if they are instances of the same class
     * and have the same {@link CardId}.
     * </p>
     *
     * @param object the object to compare with this card
     * @return {@code true} if the object is logically equal to this card;
     *         {@code false} otherwise
     */
    public final boolean equals(Object object) {
        if(this == object) return true;
        if(object == null || getClass() != object.getClass()) return false;
        Card other = (Card) object;
        return Objects.equals(this.cardId, other.cardId);
    }

    /**
     * Returns a hash code consistent with {@link #equals(Object)}.
     *
     * @return the hash code based on {@link CardId} and this card identifier
     */
    @Override
    public final int hashCode() {
        return Objects.hash(CardId.class, this.cardId);
    }

    /**
     * Accepts a visitor for parsing or visiting this card.
     * <p>
     * Concrete implementations must call the appropriate visitor method so the
     * visitor can process the concrete card type.
     * </p>
     *
     * @param visitor the visitor that will visit this card
     */
    public abstract void acceptCardParser(ICardVisitor visitor);

    /**
     * Returns the era this card belongs to.
     *
     * @return the card era as an integer
     */
    public int getEra() {
        return era;
    }
}