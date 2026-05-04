package it.polimi.ingsw.am38.network.game.gamevent;

import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;

@FunctionalInterface
public interface IEventHandlerMethod <T extends GameEvent>{
    void handle(T event);
}
