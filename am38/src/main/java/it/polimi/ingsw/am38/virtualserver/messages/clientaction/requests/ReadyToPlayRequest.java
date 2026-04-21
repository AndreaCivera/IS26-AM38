package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class ReadyToPlayRequest extends ClientGameMessage {
    private final Totem totem;

    public ReadyToPlayRequest(Totem totem) {
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }

}
