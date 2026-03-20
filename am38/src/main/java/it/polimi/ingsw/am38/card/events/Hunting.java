package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;

import java.util.List;

public class Hunting extends Event{
    private PrestigePoint prestigePointBonus;
    private PrestigePoint foodPointBonus;

    public Hunting(Integer era, Integer prestigePointBonus, Integer foodPointBonus) {
        super(era);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.foodPointBonus = new PrestigePoint(foodPointBonus);
    }

    @Override
    public void apply(List<PlayerHand> players) {
        return;
    }



}
