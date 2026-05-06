package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.DTO.TotemDTO;

public class NewPlayerStateUpdate extends ServerMessage {

    private final PlayerState playerState;
    private final TotemDTO totemDTO;

    @JsonCreator
    public NewPlayerStateUpdate(
            @JsonProperty("playerState") PlayerState playerState,
            @JsonProperty("totemDTO") TotemDTO totemDTO
    ) {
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
