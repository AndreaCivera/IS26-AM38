package it.polimi.ingsw.am38.client.exceptions;

public class FailedConnectionError extends RuntimeException {
    public FailedConnectionError(String message) {
        super(message);
    }
}
