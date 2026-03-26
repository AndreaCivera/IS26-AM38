package it.polimi.ingsw.am38.exceptions;

public class NoActionAllowedException extends RuntimeException {
    public NoActionAllowedException(String message) {
        super(message);
    }
}
