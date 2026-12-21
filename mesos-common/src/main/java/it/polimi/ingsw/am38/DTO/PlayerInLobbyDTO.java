package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.network.message.PlayerState;

import java.io.Serializable;

/**
 * Serializable lobby entry for a connected player.
 *
 * @param totemDTO the player identity shown in the lobby
 * @param playerState the player's current lobby state
 */
public record PlayerInLobbyDTO(
        TotemDTO totemDTO,
        PlayerState playerState
) implements Serializable {
}