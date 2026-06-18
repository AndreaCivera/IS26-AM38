package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

/**
 * Represents a client message requesting reconnection to a game.
 *
 * <p>This message contains the identifier of the game lobby and the {@link Totem}
 * of the player attempting to reconnect. The server uses this information to find
 * the target lobby and restore the player's connection when possible.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code gameId} and
 * {@code totem} properties.</p>
 */
public class ReconnectMessage extends ClientMessage {

    private final String gameId;
    private final Totem totem;

    /**
     * Creates a new reconnect message.
     *
     * @param gameId the identifier of the game lobby to reconnect to
     * @param totem the totem identifying the player attempting to reconnect
     */
    @JsonCreator
    public ReconnectMessage(
            @JsonProperty("gameId") String gameId,
            @JsonProperty("totem") Totem totem
    ) {
        this.gameId = gameId;
        this.totem = totem;
    }

    /**
     * Returns the identifier of the game lobby to reconnect to.
     *
     * @return the game lobby identifier
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the totem of the player attempting to reconnect.
     *
     * @return the reconnecting player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}