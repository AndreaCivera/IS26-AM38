package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

public class PlayerReconnectedUpdate extends ServerMessage {

    private final TotemDTO totem;

    @JsonCreator
    public PlayerReconnectedUpdate(
            @JsonProperty("totem") TotemDTO totem
    ) {
        this.totem = totem;
    }

    public TotemDTO getTotem() {
        return totem;
    }
}