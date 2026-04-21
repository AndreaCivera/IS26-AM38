package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public class ChooseCardRequest extends ClientGameMessage {
    private final List<CardId> cardIds;
    private final Totem  totem;

    public ChooseCardRequest(Totem totem, List<CardId> cardIds, Totem totem1) {
        this.cardIds = cardIds;
        this.totem = totem1;
    }

    public List<CardId> getCardIds() {
        return cardIds;
    }

    public Totem getTotem() {
        return totem;
    }
}
