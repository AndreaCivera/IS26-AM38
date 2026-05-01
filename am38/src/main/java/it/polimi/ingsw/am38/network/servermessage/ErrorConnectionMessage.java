package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.exceptions.ConnectionException;

public class ErrorConnectionMessage extends ServerMessage{
    private final ConnectionException connectionException;

    public ErrorConnectionMessage(ConnectionException connectionException) {
        this.connectionException = connectionException;
    }

    public ConnectionException getConnectionException() {
        return connectionException;
    }
}

