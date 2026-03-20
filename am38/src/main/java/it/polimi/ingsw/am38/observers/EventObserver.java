package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.ArrayList;
import java.util.List;

public class EventObserver {
    private List<PlayerHand> observerdPlayer;

    public EventObserver() {
        this.observerdPlayer = new ArrayList<>();
    }

    public List<PlayerHand> getListerners() {
        return observerdPlayer;
    }

    public void addListener(PlayerHand newListener){
        observerdPlayer.add(newListener);
        return;
    }

    public void applyEvent(Event event){
        event.apply(observerdPlayer);
    }
}
