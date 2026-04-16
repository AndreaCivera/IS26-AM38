package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

@FunctionalInterface
public interface IHandleRequestMethod<T extends ClientMessage>{
    void handle(T message);
}
