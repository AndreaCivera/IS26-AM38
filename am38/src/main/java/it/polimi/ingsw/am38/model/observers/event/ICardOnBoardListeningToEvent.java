package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.List;

/**
 * Defines an object that exposes event cards currently available on the board.
 * <p>
 * Implementations of this interface allow event observer logic to retrieve the
 * list of events that can be listened to or applied.
 * </p>
 */
public interface ICardOnBoardListeningToEvent {
    /**
     * Returns the event cards currently available.
     *
     * @return the list of event cards
     */
    List<Event> getEvents();
}