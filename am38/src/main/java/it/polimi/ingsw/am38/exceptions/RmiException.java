package it.polimi.ingsw.am38.exceptions;

import it.polimi.ingsw.am38.network.api.Callback;

public class RmiException extends RuntimeException {
    private final Callback callback;
    private final ConnectionErrorType errorType;

    public RmiException(String message, Callback callback, ConnectionErrorType errorType) {
        super(message);
        this.callback = callback;
        this.errorType = errorType;
    }

    public ConnectionErrorType getErrorType() {
        return errorType;
    }
    public Callback getCallback() {
        return callback;
    }
}
