package it.polimi.ingsw.am38.observers.event;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.*;
import it.polimi.ingsw.am38.card.buildings.onevent.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class EventObserver {

    private List<PlayerHand> observerdPlayer;

    private Map<EventType,List<Building>> buildings;

    public EventObserver() {
        this.observerdPlayer = new ArrayList<>();
    }

    public List<PlayerHand> getListeners() {
        return Collections.unmodifiableList(observerdPlayer);
    }

    public void addBuildingAsListener(PlayerHand newListener) {
        if (!observerdPlayer.contains(newListener)) {
            observerdPlayer.add(newListener);
        }
    }
    public void applyEvent(Event event){
        event.apply(observerdPlayer, buildings.get(event.getEventType()));
    }

    // Visitor Pattern
    public void addBuildingAsListener(BuildingOnStarvation building) {
        buildings.get(EventType.STARVATION).add(building);
    }
    public void addBuildingAsListener(BuildingOnShamanicRitual building) {buildings.get(EventType.SHAMANICRITUAL).add(building);}
    public void addBuildingAsListener(BuildingOnHunting building) {
        buildings.get(EventType.HUNTING).add(building);
    }
    public void addBuildingAsListener(BuildingOnCavePainting building) {
        buildings.get(EventType.CAVEPAINTING).add(building);
    }

}
