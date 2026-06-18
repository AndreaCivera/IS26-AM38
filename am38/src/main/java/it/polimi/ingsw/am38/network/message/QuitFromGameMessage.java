package it.polimi.ingsw.am38.network.message;

/**
 * Represents a client message requesting to quit the current game or lobby.
 *
 * <p>This message is sent by the client when the player wants to leave the
 * currently selected lobby or game. The server handles the request by disconnecting
 * the player from the current session when applicable.</p>
 */
public class QuitFromGameMessage extends ClientMessage {

    /**
     * Creates a new quit-from-game message.
     */
    public QuitFromGameMessage() {
    }
}