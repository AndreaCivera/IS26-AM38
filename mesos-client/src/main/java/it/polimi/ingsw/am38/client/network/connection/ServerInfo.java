package it.polimi.ingsw.am38.client.network.connection;

/**
 * Server endpoint discovered through the client discovery mechanism.
 *
 * @param ip the discovered server IP address
 */
public record ServerInfo(String ip) {
}