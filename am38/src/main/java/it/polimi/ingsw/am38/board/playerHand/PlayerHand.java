package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.observers.initgame.IInitListener;

public class PlayerHand {

    Totem totemId;
    ScoringTable scoringTable;

    public PlayerHand(Totem totemId) {
        this.totemId = totemId;
    }

    public Totem getTotem(){
        return totemId;
    }

    public ScoringTable getScoringTable() {
        return scoringTable;
    }

    public ModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }
}