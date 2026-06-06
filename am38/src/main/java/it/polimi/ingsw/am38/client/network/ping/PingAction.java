package it.polimi.ingsw.am38.client.network.ping;

/**
 * Functional interface for sending a ping to the server.
 *
 * <p>Implementations perform a keep-alive or health-check action directed at the
 * remote endpoint. This interface is used by {@code HeartbeatManager} to schedule
 * periodic pings. Implementations should avoid long-blocking operations; any IO
 * or lengthy work should be delegated to background tasks when appropriate.</p>
 */
@FunctionalInterface
public interface PingAction {
    /**
     * Send a ping to the server.
     *
     * <p>The method is expected to trigger a ping/heartbeat message. It should
     * return quickly; do not perform long synchronous operations here.</p>
     */
    void ping();
}
