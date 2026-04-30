package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;

public class ErrorConnectionMessage extends ServerMessage{
    private final ConnectionException connectionException;

    public ErrorConnectionMessage(ConnectionException connectionException) {
        this.connectionException = connectionException;
    }

    public ConnectionException getConnectionException() {
        return connectionException;
    }
}

