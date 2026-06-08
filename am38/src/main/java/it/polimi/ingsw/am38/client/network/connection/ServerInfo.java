package it.polimi.ingsw.am38.client.network.connection;

/**
 * Immutable data holder describing a discovered server instance.
 *
 * <p>The record currently contains the server's IP address as returned by
 * the UDP discovery mechanism.
 *
 * @param ip the IPv4 or IPv6 address of the discovered server
 */
public record ServerInfo(String ip) {
}
