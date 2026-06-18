package it.polimi.ingsw.am38.network.message;

/**
 * Represents a client ping message.
 *
 * <p>This message is sent by the client to notify the server that the connection
 * is still active. The server can use it as part of the heartbeat mechanism to
 * keep the corresponding player session alive.</p>
 */
public class Ping extends ClientMessage {

    /**
     * Creates a new ping message.
     */
    public Ping() {

    }
}