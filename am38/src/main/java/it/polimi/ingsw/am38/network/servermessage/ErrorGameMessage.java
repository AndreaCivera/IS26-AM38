package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.exceptions.GameException;

/**
 * Represents a server message containing a game-related error.
 *
 * <p>This message is sent to the client when an error occurs while processing
 * a game action. It wraps a {@link GameException}, which contains the error
 * message, the game error type and, when available, the totem of the affected
 * player.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code gameException}
 * property.</p>
 */
public class ErrorGameMessage extends ServerMessage {

    private final GameException gameException;

    /**
     * Creates a new game error message.
     *
     * @param gameException the game exception to send to the client
     */
    @JsonCreator
    public ErrorGameMessage(
            @JsonProperty("gameException") GameException gameException
    ) {
        this.gameException = gameException;
    }

    /**
     * Returns the game exception contained in this message.
     *
     * @return the game exception
     */
    public GameException getGameException() {
        return gameException;
    }
}