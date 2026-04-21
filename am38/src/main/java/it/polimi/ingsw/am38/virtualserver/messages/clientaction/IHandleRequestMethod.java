package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

@FunctionalInterface
public interface IHandleRequestMethod<T extends ClientGameMessage>{
    void handle(T message);
}
