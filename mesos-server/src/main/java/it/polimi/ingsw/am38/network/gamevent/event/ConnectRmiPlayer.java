package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.network.server.rmi.RmiClientHandler;

/**
 * Represents an event requesting the connection of an RMI client to a lobby.
 *
 * <p>This event is produced when an RMI client selects a lobby. It contains the
 * {@link RmiClientHandler} associated with the client, which is later used by the
 * lobby to accept the connection and send lobby information back to the client.</p>
 */
public class ConnectRmiPlayer extends GameEvent {
    private final RmiClientHandler handler;

    /**
     * Creates a new RMI connection event.
     *
     * @param handler the RMI client handler associated with the connecting client
     */
    public ConnectRmiPlayer(RmiClientHandler handler) {
        this.handler = handler;
    }

    /**
     * Returns the RMI client handler associated with the connecting client.
     *
     * @return the RMI client handler
     */
    public RmiClientHandler getHandler() {
        return handler;
    }
}