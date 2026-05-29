package it.polimi.ingsw.am38.network.servermessage.messsageutils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.io.Serializable;

public class EventEffect implements Serializable {

    private final TotemDTO totem;
    private final Integer newPrestigePoint;
    private final Integer newFoodPoint;

    @JsonCreator
    public EventEffect(
            @JsonProperty("totem") TotemDTO totem,
            @JsonProperty("newPrestigePoint") Integer newPrestigePoint,
            @JsonProperty("newFoodPoint") Integer newFoodPoint
    ) {
        this.totem = totem;
        this.newPrestigePoint = newPrestigePoint;
        this.newFoodPoint = newFoodPoint;
    }

    public TotemDTO getTotem() {
        return totem;
    }

    public Integer getNewPrestigePoint() {
        return newPrestigePoint;
    }

    public Integer getNewFoodPoint() {
        return newFoodPoint;
    }
}