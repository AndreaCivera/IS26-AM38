package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SetPositionMessage extends ClientMessage {

    private final Integer position;

    @JsonCreator
    public SetPositionMessage(
            @JsonProperty("position") Integer position
    ) {
        this.position = position;
    }

    public Integer getPosition() {
        return position;
    }
}