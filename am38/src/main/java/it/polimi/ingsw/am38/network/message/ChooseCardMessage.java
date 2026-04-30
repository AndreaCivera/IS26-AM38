package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public class ChooseCardMessage extends ClientMessage{
    private final List<CardId> cardIds;

    public ChooseCardMessage(Totem totem, List<CardId> cardIds) {
        this.cardIds = cardIds;
    }

    public List<CardId> getCardIds() {
        return cardIds;
    }
}
