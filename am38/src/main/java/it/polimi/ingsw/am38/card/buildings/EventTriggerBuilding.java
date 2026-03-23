package it.polimi.ingsw.am38.card.buildings;

import it.polimi.ingsw.am38.card.events.EventType;

public enum EventTriggerBuilding {
    ON_END_GAME,
    ON_END_TURN,
    ON_EVENT{
        private EventType eventType;

        public EventType getEventType() {
            return eventType;
        }
    }





}
