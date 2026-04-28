package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

@FunctionalInterface
public interface handleUpdateMessageMethod<T extends ServerMessage>{
    void handle(T message);
}
