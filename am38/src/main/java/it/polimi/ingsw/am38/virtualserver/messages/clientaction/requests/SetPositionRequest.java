package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class SetPositionRequest extends ClientGameMessage {
    private final Totem totem;
    private final Integer position;

    public SetPositionRequest(Totem totem, Integer position) {
        this.totem = totem;
        this.position = position;
    }

    public Integer getPosition() {
        return position;
    }

    public Totem getTotem() {
        return totem;
    }
}
