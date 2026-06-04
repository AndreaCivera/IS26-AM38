package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.view.ViewType;

public record ClientLaunchOptions(
        ViewType viewType,
        ConnectionProtocol connectionProtocol
){
}