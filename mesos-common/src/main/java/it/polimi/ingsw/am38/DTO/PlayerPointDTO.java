package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

/**
 * Serializable score update for a player.
 *
 * @param totem the player identity
 * @param newPrestigePoint the updated prestige points
 * @param newFoodPoint the updated food points
 */
public record PlayerPointDTO (
        TotemDTO totem,
        Integer newPrestigePoint,
        Integer newFoodPoint
) implements Serializable {
}