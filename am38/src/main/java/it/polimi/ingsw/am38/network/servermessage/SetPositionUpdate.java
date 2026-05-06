package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

public class SetPositionUpdate extends ServerMessage {

    private final Integer position;
    private final TotemDTO totem;

    @JsonCreator
    public SetPositionUpdate(
            @JsonProperty("position") Integer position,
            @JsonProperty("totem") TotemDTO totem
    ) {
        this.position = position;
        this.totem = totem;
    }

    public Integer getPosition() {
        return position;
    }

    public TotemDTO getTotem() {
        return totem;
    }
}
