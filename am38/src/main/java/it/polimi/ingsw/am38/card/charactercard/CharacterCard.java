package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.Card;

import java.util.Map;

public abstract class CharacterCard extends Card {

    public CharacterCard(Integer era){
        super(era);
    }

    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        // no-op
    }

    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("CardType", "CharacterCard");

        return attributes;
    }
}


