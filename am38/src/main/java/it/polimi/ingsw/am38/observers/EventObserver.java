package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.events.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class EventObserver {
    private List<PlayerHand> observerdPlayer;

    private Map<? extends Event,List<Building>> buildings;

    public EventObserver() {
        this.observerdPlayer = new ArrayList<>();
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
        event.apply(observerdPlayer, buildings.get(event));
    }

    public void addListener(Building building) {
        building.ha
    }
