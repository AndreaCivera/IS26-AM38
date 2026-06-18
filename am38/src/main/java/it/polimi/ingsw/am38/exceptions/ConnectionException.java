package it.polimi.ingsw.am38.exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents an exception related to connection or lobby communication errors.
 *
 * <p>This exception is used to report failures that occur during client connection,
 * lobby selection, reconnection, disconnection or other network-level operations.</p>
 *
 * <p>The exception contains a {@link ConnectionErrorType} that identifies the specific
 * category of connection error. Jackson annotations allow instances of this class to
 * be serialized and deserialized when exchanged through the network layer.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionException extends RuntimeException {

    private final ConnectionErrorType errorType;

    /**
     * Creates a new connection exception with the specified message and error type.
     *
     * @param message the error message describing the connection failure
     * @param errorType the type of connection error
     */
    @JsonCreator
    public ConnectionException(
            @JsonProperty("message") String message,
            @JsonProperty("errorType") ConnectionErrorType errorType
    ) {
        super(message);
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
}