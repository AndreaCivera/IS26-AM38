package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class Ping extends ClientNetworkMessage{
    Totem totem;

    public Ping(Totem totem){
        this.totem = totem;
    }

    public Totem getTotem() {
        return totem;
    }
}
