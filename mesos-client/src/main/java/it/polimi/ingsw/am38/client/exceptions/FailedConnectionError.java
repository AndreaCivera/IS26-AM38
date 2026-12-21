package it.polimi.ingsw.am38.client.exceptions;

/**
 * Represents an exception thrown when a client connection attempt fails.
 *
 * <p>This exception is used on the client side to signal that a connection to the
 * server could not be established or completed successfully.</p>
 */
public class FailedConnectionError extends RuntimeException {

    /**
     * Creates a new failed connection error with the specified message.
     *
     * @param message the message describing the connection failure
     */
    public FailedConnectionError(String message) {
        super(message);
    }
}
