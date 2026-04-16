package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.Map;

public abstract class Characters extends Card {

    public Characters(Integer era, CardId cardId) {
        super(era, cardId);
    }

    public abstract void onDrawFromCardOnBoard(PlayerHand playerHand);

    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("CardType", "CharacterCard");

        return attributes;
    }

    @Override
    public void acceptCardParser(ICardVisitor visitor) {
        visitor.addCard(this);
    }
}


