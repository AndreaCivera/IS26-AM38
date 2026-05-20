package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

public class PlayerDisconnectedUpdate extends ServerMessage {

    private final TotemDTO totem;

    @JsonCreator
    public PlayerDisconnectedUpdate(
            @JsonProperty("totem") TotemDTO totem
    ) {
        this.totem = totem;
    }

    public TotemDTO getTotem() {
        return totem;
    }
}
