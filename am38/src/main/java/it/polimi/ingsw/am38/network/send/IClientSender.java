package it.polimi.ingsw.am38.network.send;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

public interface IClientSender {
    void send(ServerMessage message) throws Exception;

    void close();

    boolean isAlive();
}
