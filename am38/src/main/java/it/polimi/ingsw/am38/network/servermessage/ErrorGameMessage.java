package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.exceptions.GameException;

public class ErrorGameMessage extends ServerMessage {

    private final GameException gameException;

    @JsonCreator
    public ErrorGameMessage(
            @JsonProperty("gameException") GameException gameException
    ) {
        this.gameException = gameException;
    }

    public GameException getGameException() {
        return gameException;
    }
}
