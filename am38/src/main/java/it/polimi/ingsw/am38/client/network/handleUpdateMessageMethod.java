package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

@FunctionalInterface
public interface handleUpdateMessageMethod<T extends ServerMessage>{
    void handle(T message);
}
