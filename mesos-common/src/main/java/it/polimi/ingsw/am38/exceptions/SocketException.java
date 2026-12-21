package it.polimi.ingsw.am38.exceptions;

import java.net.Socket;

/**
 * Represents an exception related to a TCP socket client operation.
 *
 * <p>This exception is used to report connection or communication errors involving
 * a socket client. It stores the affected {@link Socket}, so the caller can send an
 * error response to the proper client when possible, and a {@link ConnectionErrorType}
 * describing the specific error.</p>
 */
public class SocketException extends RuntimeException {
    private final Socket socket;
    private final ConnectionErrorType errorType;

    /**
     * Creates a new socket exception with the specified message, socket and error type.
     *
     * @param message the message describing the socket-related error
     * @param socket the socket associated with the affected client
     * @param errorType the type of connection error
     */
    public SocketException(String message, Socket socket, ConnectionErrorType errorType) {
        super(message);
        this.socket = socket;
        this.errorType = errorType;
    }

    /**
     * Returns the socket associated with the affected client.
     *
     * @return the client socket
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * Returns the type of connection error represented by this exception.
     *
     * @return the connection error type
     */
    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}