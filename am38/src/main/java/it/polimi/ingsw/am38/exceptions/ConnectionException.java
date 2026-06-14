package it.polimi.ingsw.am38.exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionException extends RuntimeException {

    private final ConnectionErrorType errorType;

    @JsonCreator
    public ConnectionException(
            @JsonProperty("message") String message,
            @JsonProperty("errorType") ConnectionErrorType errorType
    ) {
        super(message);
        this.errorType = errorType;
    }

    public ConnectionErrorType getErrorType() {
        return errorType;
    }
}