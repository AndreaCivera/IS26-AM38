package it.polimi.ingsw.am38.exceptions;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.errortype.ErrorType;

public class GameException extends RuntimeException {
    private final ErrorType errorType;
    public GameException(String message, ErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public GameException(ErrorType errorType) {
        this.errorType = errorType;
    }

    public ErrorType getErrorType() {
        return errorType;
    }
}
