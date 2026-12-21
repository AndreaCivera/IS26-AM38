package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;

/**
 * Represents a server message notifying the client about an RMI connection error.
 *
 * <p>This message is used on the client side to report an error related to the RMI
 * connection. It contains a {@link ConnectionErrorType} describing the specific
 * connection failure.</p>
 */
public class ErrorRmiConnectionMessage extends ServerMessage {
    private final ConnectionErrorType errorType;

    /**
     * Creates a new RMI connection error message.
     *
     * @param errorType the type of RMI connection error
     */
    public ErrorRmiConnectionMessage(ConnectionErrorType errorType) {
        this.errorType = errorType;
    }

    /**
     * Returns the type of RMI connection error.
     *
     * @return the connection error type
     */
    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}