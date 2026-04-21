package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.IDTOObject;
import it.polimi.ingsw.am38.virtualview.mapper.DTOVisitor;


import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public abstract class Card implements IDTOObject<CardDTO>{
    private final CardId cardId;

    private final int era;

    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }

    public CardDTO toDTO(DTOVisitor dtoVisitor) {
        return new CardDTO(this.cardId);
    }

    protected Map<String, Object> buildAttributesMap(){
        Map<String, Object> attributes = new LinkedHashMap<>();
        attributes.put("Era", era);
        return attributes;
    }

    //Logical equality between cards: same class and same identifying attributes
    public final boolean equals(Object object) {
        if(this == object) return true;
        if(object == null || getClass() != object.getClass()) return false;
        Card other = (Card) object;
        return Objects.equals(this.buildAttributesMap(), other.buildAttributesMap());
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), buildAttributesMap());
    }

    public abstract void acceptCardParser(ICardVisitor visitor);
}
