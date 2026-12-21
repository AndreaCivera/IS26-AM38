package it.polimi.ingsw.am38.exceptions;

/**
 * Represents an exception thrown when an invalid game era is encountered.
 *
 * <p>This exception is used to signal that an operation refers to an era that is
 * not valid in the current game context.</p>
 */
public class NoValidEraException extends RuntimeException {

    /**
     * Creates a new no-valid-era exception with the specified message.
     *
     * @param message the message describing why the era is not valid
     */
    public NoValidEraException(String message) {
        super(message);
    }
}