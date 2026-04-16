package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.virtualserver.messages.clientactions.IClientMessage;

public interface IVirtualServer {
    void sendMessage(IClientMessage msg);
}
