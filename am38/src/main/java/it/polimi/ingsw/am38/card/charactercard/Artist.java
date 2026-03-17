package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Artist extends CharacterCard {
    public Artist(int era, int prestigePoints) {
        super(era, prestigePoints);
    }

    public Artist() {
        super();
    }

        @Override
    public String showType() {
        return "Artist";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(showType());
    }
}
