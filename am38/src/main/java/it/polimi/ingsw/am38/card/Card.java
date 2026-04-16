package it.polimi.ingsw.am38.card;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.utilities.CardId;


import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public abstract class Card {
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final CardId cardId;

    private final int era;

    public Card(Integer era, CardId cardId) {
        this.era = era;
        this.cardId = cardId;
    }


    public int getEra() {
        return era;
    }

    protected Map<String, Object> buildAttributesMap(){
        Map<String, Object> attributes = new LinkedHashMap<>();
        attributes.put("Era", era);
        return attributes;
    }

    public String getAttributes(){
        try{
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(buildAttributesMap());
        }
        catch(JsonProcessingException e){
            return "{\"Errore\": \"impossibile serializzare gli attributi\"}";
        }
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
