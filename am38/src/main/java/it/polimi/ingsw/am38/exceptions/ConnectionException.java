package it.polimi.ingsw.am38.exceptions;

public class ConnectionException extends RuntimeException {
    private final ConnectionErrorType errorType;
    public ConnectionException(String message, ConnectionErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public ConnectionErrorType getErrorType(){
        return errorType;
    }
}
