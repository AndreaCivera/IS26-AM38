package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.exceptions.ConnectionException;

/**
 * Represents a server message containing a connection-related error.
 *
 * <p>This message is sent to the client when a connection or lobby operation fails,
 * such as lobby selection, player connection, reconnection or invalid connection
 * commands. It wraps a {@link ConnectionException}, which contains both the error
 * message and the corresponding connection error type.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code connectionException}
 * property.</p>
 */
public class ErrorConnectionMessage extends ServerMessage {

    private final ConnectionException connectionException;

    /**
     * Creates a new connection error message.
     *
     * @param connectionException the connection exception to send to the client
     */
    @JsonCreator
    public ErrorConnectionMessage(
            @JsonProperty("connectionException") ConnectionException connectionException
    ) {
        this.connectionException = connectionException;
    }

    /**
     * Returns the connection exception contained in this message.
     *
     * @return the connection exception
     */
    public ConnectionException getConnectionException() {
        return connectionException;
    }
}