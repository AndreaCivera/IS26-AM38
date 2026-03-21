package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Picker extends CharacterCard{
    public Picker(Integer era) {
        super(era);
    }

    @Override
    public String showType() {
        return "Picker";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.PICKER);
    }
}
