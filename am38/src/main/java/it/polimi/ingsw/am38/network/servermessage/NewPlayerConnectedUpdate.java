package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

public class NewPlayerConnectedUpdate extends ServerMessage {

    private final TotemDTO newPlayer;

    @JsonCreator
    public NewPlayerConnectedUpdate(
            @JsonProperty("newPlayer") TotemDTO newPlayer
    ) {
        this.newPlayer = newPlayer;
    }

    public TotemDTO getNewPlayer() {
        return newPlayer;
    }
}
