package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;

/**
 * Represents a client message requesting the addition of a player to a lobby.
 *
 * <p>This message contains the color and player name chosen by the client. The
 * server uses this information to create the player's totem and add the player
 * to the selected lobby.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code color} and
 * {@code playerName} properties.</p>
 */
public class AddPlayerMessage extends ClientMessage {

    private final ColorType color;
    private final String playerName;

    /**
     * Creates a new add-player message.
     *
     * @param color the color chosen by the player
     * @param playerName the name chosen by the player
     */
    @JsonCreator
    public AddPlayerMessage(
            @JsonProperty("color") ColorType color,
            @JsonProperty("playerName") String playerName
    ) {
        this.color = color;
        this.playerName = playerName;
    }

    /**
     * Returns the color chosen by the player.
     *
     * @return the selected color
     */
    public ColorType getColor() {
        return color;
    }

    /**
     * Returns the name chosen by the player.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }
}