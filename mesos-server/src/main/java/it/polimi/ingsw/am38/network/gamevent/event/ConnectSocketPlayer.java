package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.network.server.SocketClientHandler;

/**
 * Represents an event requesting the connection of a socket client to a lobby.
 *
 * <p>This event is produced when a TCP socket client selects a lobby. It contains
 * the {@link SocketClientHandler} associated with the client connection, which is
 * later used by the lobby to accept the connection and send lobby information back
 * to the client.</p>
 */
public class ConnectSocketPlayer extends GameEvent {
    private final SocketClientHandler socketClientHandler;

    /**
     * Creates a new socket connection event.
     *
     * @param socketClientHandler the socket client handler associated with the connecting client
     */
    public ConnectSocketPlayer(SocketClientHandler socketClientHandler) {
        this.socketClientHandler = socketClientHandler;
    }

    /**
     * Returns the socket client handler associated with the connecting client.
     *
     * @return the socket client handler
     */
    public SocketClientHandler getSocketClientHandler() {
        return socketClientHandler;
    }
}