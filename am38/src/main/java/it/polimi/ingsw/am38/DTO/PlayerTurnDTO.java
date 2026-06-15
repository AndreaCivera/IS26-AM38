package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.gamestate.TurnType;

import java.io.Serializable;

public record PlayerTurnDTO(
        TotemDTO totem,
        TurnType turnType
) implements Serializable {
}
