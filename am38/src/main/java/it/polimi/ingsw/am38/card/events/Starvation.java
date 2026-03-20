package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.PrestigePoint;

import java.util.List;

public class Starvation extends Event{
    private final PrestigePoint prestigePointMalus;

    public Starvation(Integer era, Integer prestigePointMalus) {
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
        super(era);
    }

    @Override
    public void apply(List<PlayerHand> players) {
        for(PlayerHand player : players){
            // Da completare
        }
        return;
    }
}
