package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.view.ViewType;

/**
 * Startup options selected before launching the client.
 *
 * @param viewType the client interface to start
 * @param connectionProtocol the transport protocol to use
 */
public record ClientLaunchOptions(
        ViewType viewType,
        ConnectionProtocol connectionProtocol
){
}