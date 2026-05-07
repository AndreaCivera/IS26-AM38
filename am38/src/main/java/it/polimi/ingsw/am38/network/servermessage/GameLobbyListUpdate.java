package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;

public class GameLobbyListUpdate extends ServerMessage {

    private final List<GameParameters> gameList;

    @JsonCreator
    public GameLobbyListUpdate(
            @JsonProperty("gameList") List<GameParameters> gameList
    ) {
        this.gameList = gameList;
    }

    public List<GameParameters> getGameList() {
        return gameList;
    }
}