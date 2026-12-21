package it.polimi.ingsw.am38.client.network.connection;

/**
 * Transport protocols available for client-server communication.
 * <p>
 * The selected protocol determines which networking implementation is used by
 * the client connection layer.
 * </p>
 */
public enum ConnectionProtocol {

    /**
     * TCP socket-based communication.
     */
    SOCKET,

    /**
     * Java RMI-based communication.
     */
    RMI
}