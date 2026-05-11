package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.List;
import java.util.Map;

public class SelectedGameLobbyUpdate extends ServerMessage {

    private final Map<TotemDTO, PlayerState> players;

    @JsonCreator
    public SelectedGameLobbyUpdate(
            @JsonProperty("players") Map<TotemDTO, PlayerState> players
    ) {
        this.players = players;
    }

    public Map<TotemDTO, PlayerState> getPlayersMap() {
        return players;
    }
}
