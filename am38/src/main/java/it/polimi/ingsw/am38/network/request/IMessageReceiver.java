package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

public interface IMessageReceiver {
    void handle(ClientMessage message);
}
