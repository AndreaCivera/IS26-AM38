package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

public class PlayerDisconnected extends GameEvent{
    private final Totem totem;

    public PlayerDisconnected(Totem totem){
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }
}
