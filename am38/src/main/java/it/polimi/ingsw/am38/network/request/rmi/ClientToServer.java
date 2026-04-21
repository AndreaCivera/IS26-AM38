package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

public interface ClientToServer {
    void sendAction(ClientGameMessage message);
}
