package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class SetPositionUpdate {
    private final Integer position;
    private final Totem totem;

    public SetPositionUpdate(Integer position, Totem totem) {
        this.position = position;
        this.totem = totem;
    }

    public Integer getPosition() {
        return position;
    }
    public Totem getTotem() {
        return totem;
    }
}
