package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

public interface ClientToServer {
    void sendAction(ClientMessage message);
}
