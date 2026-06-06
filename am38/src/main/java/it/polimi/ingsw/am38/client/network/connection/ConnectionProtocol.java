package it.polimi.ingsw.am38.client.network.connection;

/**
 * Supported connection transport protocols used by the client to reach a
 * game server. The application currently supports two implementations:
 *
 * <ul>
 *   <li>{@link #SOCKET} - plain TCP socket-based communication.</li>
 *   <li>{@link #RMI} - Java RMI-based remote method invocation.</li>
 * </ul>
 *
 * Choose the protocol based on server configuration and deployment
 * environment.
 */
public enum ConnectionProtocol {
    SOCKET,
    RMI
}
