package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

public record PlayerPointDTO (
     TotemDTO totem,
     Integer newPrestigePoint,
     Integer newFoodPoint
) implements Serializable {
}
