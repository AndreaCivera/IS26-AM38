package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class PlayerDisconnected extends GameEvent{
    private final Totem totem;

    public PlayerDisconnected(Totem totem){
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }
}
