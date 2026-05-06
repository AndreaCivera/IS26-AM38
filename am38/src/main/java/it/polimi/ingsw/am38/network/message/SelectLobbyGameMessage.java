package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SelectLobbyGameMessage extends ClientMessage {

    private final String lobbyId;

    @JsonCreator
    public SelectLobbyGameMessage(
            @JsonProperty("lobbyId") String lobbyId
    ) {
        this.lobbyId = lobbyId;
    }

    public String getLobbyId() {
        return lobbyId;
    }
}