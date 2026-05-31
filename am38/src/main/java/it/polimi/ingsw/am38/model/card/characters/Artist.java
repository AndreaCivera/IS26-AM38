package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.Map;

public class Artist extends Characters {
    public Artist(Integer era, CardId cardId) {
        super(era, cardId);
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        playerHand.getScoringTable().incrementCharacters(CharacterType.ARTIST);
    }
}
