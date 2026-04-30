package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public class ChooseCard extends GameEvent {
    private final List<CardId> cardIds;
    private final Totem  totem;

    public ChooseCard(Totem totem, List<CardId> cardIds) {
        this.cardIds = cardIds;
        this.totem = totem;
    }

    public List<CardId> getCardIds() {
        return cardIds;
    }

    public Totem getTotem() {
        return totem;
    }
}
