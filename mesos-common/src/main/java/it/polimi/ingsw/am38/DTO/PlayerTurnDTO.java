package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.gamestate.TurnType;

import java.io.Serializable;

/**
 * Serializable entry in the player turn order.
 *
 * @param totem the player assigned to the turn
 * @param turnType the kind of turn to perform
 */
public record PlayerTurnDTO(
        TotemDTO totem,
        TurnType turnType
) implements Serializable {
}