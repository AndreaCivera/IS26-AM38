package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class SetPosition extends GameEvent {
    private final Totem totem;
    private final Integer position;

    public SetPosition(Totem totem, Integer position) {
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
