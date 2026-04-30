package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.message.ClientMessage;

@FunctionalInterface
public interface HandleClientTCPMessageMethod<T extends ClientMessage>{
    void handle(T message) throws Exception;
}
