package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;


import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public abstract class Card{
    private final CardId cardId;

    private final int era;

    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }

    public CardId getCardId() {
        return cardId;
    }

    //Logical equality between cards: same class and same identifying attributes
    public final boolean equals(Object object) {
        if(this == object) return true;
        if(object == null || getClass() != object.getClass()) return false;
        Card other = (Card) object;
        return Objects.equals(this.cardId, other.cardId);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(CardId.class, this.cardId);
    }

    public abstract void acceptCardParser(ICardVisitor visitor);

    public int getEra() {
        return era;
    }
}
