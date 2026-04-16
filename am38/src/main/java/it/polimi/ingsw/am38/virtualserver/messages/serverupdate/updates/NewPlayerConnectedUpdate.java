package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

public class NewPlayerConnectedUpdate extends ServerMessage {
    private final TotemDTO newPlayer;
    public NewPlayerConnectedUpdate(TotemDTO newPlayer, Totem receiver) {
        super(receiver);
        this.newPlayer = newPlayer;
    }

    public TotemDTO getNewPlayer() {
        return newPlayer;
    }


}
