package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;

public class AcceptedConnectionUpdate extends ServerMessage{
    private final Totem totem;


    public AcceptedConnectionUpdate(Totem totem) {
        this.totem = totem;
    }


    public Totem getTotem() {
        return totem;
    }
}
