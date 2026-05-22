package it.polimi.ingsw.am38.model.observers.event;

import it.polimi.ingsw.am38.model.card.events.Event;

import java.util.List;

public interface ICardOnBoardListeningToEvent {
    List<Event> getEvents();
}
