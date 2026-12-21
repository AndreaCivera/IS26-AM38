package it.polimi.ingsw.am38.exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

/**
 * Represents an exception related to game logic errors.
 *
 * <p>This exception is used to report errors that occur during the execution of
 * game actions. It contains an {@link ErrorType} describing the specific category
 * of error and, when available, the {@link Totem} of the player affected by the
 * error.</p>
 *
 * <p>The Jackson annotations allow this exception to be serialized and deserialized
 * when sent through the network layer. Runtime exception fields that are not useful
 * for client communication are ignored during JSON serialization.</p>
 */
@JsonIgnoreProperties({
        "stackTrace",
        "cause",
        "suppressed",
        "localizedMessage"
})
public class GameException extends RuntimeException {

    private final ErrorType errorType;
    private final Totem totem;

    /**
     * Creates a new game exception with the specified message, error type and player totem.
     *
     * @param message the error message describing the game error
     * @param errorType the type of game error
     * @param totem the totem of the player affected by the error
     */
    @JsonCreator
    public GameException(
            @JsonProperty("message") String message,
            @JsonProperty("errorType") ErrorType errorType,
            @JsonProperty("totem") Totem totem
    ) {
        super(message);
        this.errorType = errorType;
        this.totem = totem;
    }

    /**
     * Returns the type of game error represented by this exception.
     *
     * @return the game error type
     */
    public ErrorType getErrorType() {
        return errorType;
    }

    /**
     * Returns the totem of the player affected by the error.
     *
     * @return the affected player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}