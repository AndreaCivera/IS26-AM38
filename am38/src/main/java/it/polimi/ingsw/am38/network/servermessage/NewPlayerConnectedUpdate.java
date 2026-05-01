package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

public class NewPlayerConnectedUpdate extends ServerMessage {
    private final TotemDTO newPlayer;
    public NewPlayerConnectedUpdate(TotemDTO newPlayer) {
        super();
        this.newPlayer = newPlayer;
    }

    public TotemDTO getNewPlayer() {
        return newPlayer;
    }


}
