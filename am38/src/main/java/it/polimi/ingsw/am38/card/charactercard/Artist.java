package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Artist extends CharacterCard {
    public Artist(Integer era){
        super(era);
    }
    @Override
    public String showType() {
        return "Artist";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.ARTIST);
    }
}
