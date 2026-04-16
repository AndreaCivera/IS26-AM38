package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;

import java.util.Map;

public class Picker extends Characters {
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

        attributes.put("CharacterType", CharacterType.PICKER);

        return attributes;
    }
}
