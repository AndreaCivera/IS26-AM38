package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.network.servermessage.ServerMessage;

@FunctionalInterface
public interface HandleUpdateMessageMethod<T extends ServerMessage>{
    void handle(T message);
}
