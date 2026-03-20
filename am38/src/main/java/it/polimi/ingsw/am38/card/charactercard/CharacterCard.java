package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.Card;

public abstract class CharacterCard extends Card {

    public CharacterCard(Integer era){
        super(era);
    }

    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        // no-op
    }
}


