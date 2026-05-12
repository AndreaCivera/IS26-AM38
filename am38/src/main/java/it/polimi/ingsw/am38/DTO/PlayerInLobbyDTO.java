package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.network.message.PlayerState;

public record PlayerInLobbyDTO(
        TotemDTO totemDTO,
        PlayerState playerState
) {
}
