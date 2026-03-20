package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;

import java.util.List;

public class CavePainting extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;
    public CavePainting(Integer era, Integer prestigePointBonus, Integer prestigePointMalus) {
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
        super(era);
    }

    @Override
    public void apply(List<PlayerHand> players) {
        return;
    }
}
