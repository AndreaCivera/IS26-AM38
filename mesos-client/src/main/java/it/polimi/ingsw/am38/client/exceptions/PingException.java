package it.polimi.ingsw.am38.client.exceptions;

/**
 * Represents an exception thrown when a ping operation fails.
 *
 * <p>This exception is used on the client side to signal errors related to heartbeat
 * or ping communication with the server.</p>
 */
public class PingException extends RuntimeException {

    /**
     * Creates a new ping exception with the specified message.
     *
     * @param message the message describing the ping failure
     */
    public PingException(String message) {
        super(message);
    }
}