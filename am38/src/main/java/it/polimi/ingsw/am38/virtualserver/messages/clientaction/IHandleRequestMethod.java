package it.polimi.ingsw.am38.virtualserver.messages.clientaction;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.GameEvent;

@FunctionalInterface
public interface IHandleRequestMethod<T extends GameEvent>{
    void handle(T message);
}
