package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.cardOnBoard.ICardVisitor;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.CardId;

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


