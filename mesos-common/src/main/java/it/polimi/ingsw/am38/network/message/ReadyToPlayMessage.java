package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Represents a client message declaring that the player is ready to play.
 *
 * <p>This message is sent by the client when the player confirms they are ready
 * to start the game. The server uses it to update the player's state in the lobby
 * and to start the game when all required players are ready.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization.</p>
 */
public class ReadyToPlayMessage extends ClientMessage {

    /**
     * Creates a new ready-to-play message.
     */
    @JsonCreator
    public ReadyToPlayMessage() {
    }
}