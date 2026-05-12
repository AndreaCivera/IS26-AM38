package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SelectedGameLobbyUpdate extends ServerMessage {

    private final List<PlayerInLobbyDTO> playerInLobby;

    @JsonCreator
    public SelectedGameLobbyUpdate(
            @JsonProperty("playerInLobby") List<PlayerInLobbyDTO> playerInLobby
    ) {
        this.playerInLobby = playerInLobby;
    }

    public List<PlayerInLobbyDTO> getPlayerInLobby() {
        return playerInLobby;
    }
}
