package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

public class NewPlayerStateUpdate extends ServerMessage{
    private final PlayerState playerState;
    private final TotemDTO totemDTO;

    public NewPlayerStateUpdate(PlayerState playerState, TotemDTO totemDTO) {
        this.playerState = playerState;
        this.totemDTO = totemDTO;
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public TotemDTO getTotemDTO() {
        return totemDTO;
    }
}
