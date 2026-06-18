package it.polimi.ingsw.am38.exceptions;

/**
 * Represents an exception thrown when a game start request is not valid.
 *
 * <p>This exception is used to signal that the game start flow has been invoked
 * in an invalid context, for example when the game configuration or the current
 * state does not allow the game to start.</p>
 */
public class NoValidGameStartCallException extends RuntimeException {

    /**
     * Creates a new no-valid-game-start-call exception with the specified message.
     *
     * @param message the message describing why the game start request is not valid
     */
    public NoValidGameStartCallException(String message) {
        super(message);
    }
}