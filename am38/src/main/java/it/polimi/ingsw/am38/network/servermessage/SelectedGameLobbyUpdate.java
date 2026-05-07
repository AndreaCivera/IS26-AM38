package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.List;

public class SelectedGameLobbyUpdate extends ServerMessage {

    private final List<TotemDTO> players;

    @JsonCreator
    public SelectedGameLobbyUpdate(
            @JsonProperty("players") List<TotemDTO> players
    ) {
        this.players = players;
    }

    public List<TotemDTO> getPlayers() {
        return players;
    }
}
