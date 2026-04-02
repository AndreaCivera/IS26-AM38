package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.card.events.Event;

import java.util.List;

public interface ICardOnBoardListeningToEvent {
    List<Event> getEvents();
}
