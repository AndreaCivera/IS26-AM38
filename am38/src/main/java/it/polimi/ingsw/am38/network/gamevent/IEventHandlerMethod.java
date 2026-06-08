package it.polimi.ingsw.am38.network.gamevent;

import it.polimi.ingsw.am38.network.gamevent.event.GameEvent;

@FunctionalInterface
public interface IEventHandlerMethod <T extends GameEvent>{
    void handle(T event);
}
