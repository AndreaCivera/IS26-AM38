package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;

public class ErrorSocketConnectionMessage extends ServerMessage {
    private final ConnectionErrorType errorType;

    public ErrorSocketConnectionMessage(ConnectionErrorType errorType) {
        this.errorType = errorType;
    }

    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}
