package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.*;
import it.polimi.ingsw.am38.card.buildings.onevent.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.*;

public class EventObserver {

    private List<PlayerHand> observerdPlayer;

    private Map<EventType,List<Building>> buildings;

    public EventObserver() {
        this.observerdPlayer = new ArrayList<>();
        this.buildings = new HashMap<>();
        for (EventType eventType : EventType.values()) {
            buildings.put(eventType, new ArrayList<>());
        }
    }

    public List<PlayerHand> getListeners() {
        return Collections.unmodifiableList(observerdPlayer);
    }

    public void addListener(PlayerHand newListener) {
        if (!observerdPlayer.contains(newListener)) {
            observerdPlayer.add(newListener);
        }
    }
    public void applyEvent(Event event){
        event.apply(observerdPlayer, buildings.get(event.getEventType()));
    }

    // Visitor Pattern
    public void addListener(BuildingOnStarvation building) {
        buildings.get(EventType.STARVATION).add(building);
    }
    public void addListener(BuildingOnShamanicRitual building) {buildings.get(EventType.SHAMANICRITUAL).add(building);}
    public void addListener(BuildingOnHunting building) {
        buildings.get(EventType.HUNTING).add(building);
    }
    public void addListener(BuildingOnCavePainting building) {
        buildings.get(EventType.CAVEPAINTING).add(building);
    }

}
