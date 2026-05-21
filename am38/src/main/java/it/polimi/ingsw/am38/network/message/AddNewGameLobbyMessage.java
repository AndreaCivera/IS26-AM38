package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.game.GameParameters;

public class AddNewGameLobbyMessage extends ClientMessage {

    private final GameParameters gameParameters;

    @JsonCreator
    public AddNewGameLobbyMessage(
            @JsonProperty("gameParameters") GameParameters gameParameters
    ) {
        this.gameParameters = gameParameters;
    }

    public GameParameters getGameParameters() {
        return gameParameters;
    }
}