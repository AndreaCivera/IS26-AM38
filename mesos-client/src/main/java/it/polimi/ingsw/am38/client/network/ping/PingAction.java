package it.polimi.ingsw.am38.client.network.ping;

/**
 * Represents an action that sends a ping to the server.
 *
 * <p>Implementations perform a keep-alive or health check operation directed at
 * the remote endpoint. This interface is used by {@link HeartbeatManager} to
 * schedule periodic ping messages.</p>
 *
 * <p>Implementations should return quickly and avoid long blocking operations.
 * Any expensive I/O or lengthy work should be delegated to background tasks when
 * appropriate.</p>
 */
@FunctionalInterface
public interface PingAction {

    /**
     * Sends a ping to the server.
     *
     * <p>This method is expected to trigger a ping or heartbeat message and should
     * return quickly.</p>
     */
    void ping();
}