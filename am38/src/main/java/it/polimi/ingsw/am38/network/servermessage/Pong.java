package it.polimi.ingsw.am38.network.servermessage;

/**
 * Represents a server pong message.
 *
 * <p>This message is sent by the server as a heartbeat response to a client
 * {@code Ping}. The client uses it to confirm that the server connection is still
 * active.</p>
 */
public class Pong extends ServerMessage {

    /**
     * Creates a new pong message.
     */
    public Pong() {
    }
}