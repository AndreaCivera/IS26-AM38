package it.polimi.ingsw.am38.exceptions;

import it.polimi.ingsw.am38.network.api.Callback;

/**
 * Represents an exception related to an RMI client operation.
 *
 * <p>This exception is used to report connection or communication errors involving
 * an RMI client. It stores the client {@link Callback}, so the caller can notify the
 * affected client, and a {@link ConnectionErrorType} describing the specific error.</p>
 */
public class RmiException extends RuntimeException {
    private final Callback callback;
    private final ConnectionErrorType errorType;

    /**
     * Creates a new RMI exception with the specified message, callback and error type.
     *
     * @param message the message describing the RMI error
     * @param callback the callback associated with the affected RMI client
     * @param errorType the type of connection error
     */
    public RmiException(String message, Callback callback, ConnectionErrorType errorType) {
        super(message);
        this.callback = callback;
        this.errorType = errorType;
    }

    /**
     * Returns the type of connection error represented by this exception.
     *
     * @return the connection error type
     */
    public ConnectionErrorType getErrorType() {
        return errorType;
    }

    /**
     * Returns the callback associated with the affected RMI client.
     *
     * @return the RMI client callback
     */
    public Callback getCallback() {
        return callback;
    }
}