package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;

import java.util.Map;

public abstract class Character extends Card {

    public Character(Integer era){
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

    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard((Character) this);
    }
}


