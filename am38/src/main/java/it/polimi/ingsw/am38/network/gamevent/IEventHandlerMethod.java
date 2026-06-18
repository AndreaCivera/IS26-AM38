package it.polimi.ingsw.am38.network.gamevent;

import it.polimi.ingsw.am38.network.gamevent.event.GameEvent;

/**
 * Represents a handler method for a specific type of game event.
 *
 * <p>This functional interface is intended to be used with event-processing logic
 * that associates each {@link GameEvent} subtype with the method responsible for
 * handling it.</p>
 *
 * @param <T> the type of game event handled by this method
 */
@FunctionalInterface
public interface IEventHandlerMethod<T extends GameEvent> {

    /**
     * Handles the specified game event.
     *
     * @param event the event to handle
     */
    void handle(T event);
}