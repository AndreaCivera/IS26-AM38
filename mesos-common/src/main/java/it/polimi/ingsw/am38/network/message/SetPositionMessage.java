package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a client message requesting to set a player's position.
 *
 * <p>This message contains the position selected by the client, usually referring
 * to a cell on the bidding trail. The server uses this value to create and process
 * the corresponding set-position game event.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code position} property.</p>
 */
public class SetPositionMessage extends ClientMessage {

    private final Integer position;

    /**
     * Creates a new set-position message.
     *
     * @param position the selected position
     */
    @JsonCreator
    public SetPositionMessage(
            @JsonProperty("position") Integer position
    ) {
        this.position = position;
    }

    /**
     * Returns the selected position.
     *
     * @return the selected position
     */
    public Integer getPosition() {
        return position;
    }
}