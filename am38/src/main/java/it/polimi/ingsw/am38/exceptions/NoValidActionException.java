package it.polimi.ingsw.am38.exceptions;

/**
 * Represents an exception thrown when no valid action is available or executable.
 *
 * <p>This exception is used to signal that an attempted operation cannot be completed
 * because it does not correspond to any valid action in the current context.</p>
 */
public class NoValidActionException extends RuntimeException {

    /**
     * Creates a new no-valid-action exception with the specified message.
     *
     * @param message the message describing why no valid action is available
     */
    public NoValidActionException(String message) {
        super(message);
    }
}