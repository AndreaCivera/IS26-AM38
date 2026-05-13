package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.exceptions.ConnectionException;

public class ErrorConnectionMessage extends ServerMessage {

    private final ConnectionException connectionException;

    @JsonCreator
    public ErrorConnectionMessage(
            @JsonProperty("connectionException") ConnectionException connectionException
    ) {
        this.connectionException = connectionException;
    }

    public ConnectionException getConnectionException() {
        return connectionException;
    }
}