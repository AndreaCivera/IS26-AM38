package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.Card;

public abstract class CharacterCard extends Card {

    public CharacterCard(int era, int prestigePoints) {
        super(era, prestigePoints);
    }

    public CharacterCard() {
        super();
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        // no-op
    }
}


