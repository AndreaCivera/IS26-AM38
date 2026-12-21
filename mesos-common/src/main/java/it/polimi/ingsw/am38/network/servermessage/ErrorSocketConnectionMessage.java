package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;

/**
 * Represents a server message notifying the client about a socket connection error.
 *
 * <p>This message is used on the client side to report an error related to the TCP
 * socket connection. It contains a {@link ConnectionErrorType} describing the
 * specific connection failure.</p>
 */
public class ErrorSocketConnectionMessage extends ServerMessage {
    private final ConnectionErrorType errorType;

    /**
     * Creates a new socket connection error message.
     *
     * @param errorType the type of socket connection error
     */
    public ErrorSocketConnectionMessage(ConnectionErrorType errorType) {
        this.errorType = errorType;
    }

    /**
     * Returns the type of socket connection error.
     *
     * @return the connection error type
     */
    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}