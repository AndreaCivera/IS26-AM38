package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

import java.util.Map;

public class Picker extends CharacterCard{
    public Picker(Integer era) {
        super(era);
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.PICKER);
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Character", "Picker");

        return attributes;
    }
}
