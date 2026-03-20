package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.Card;

import java.util.List;

public abstract class Event extends Card {
    public Event(Integer era){
        super(era);
    }

    public abstract void apply(List<PlayerHand> players);

}
