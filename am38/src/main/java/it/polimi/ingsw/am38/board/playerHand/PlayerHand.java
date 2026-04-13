package it.polimi.ingsw.am38.board.playerHand;


public class PlayerHand {

    Totem totemId;
    ScoringTable scoringTable;

    public PlayerHand(Totem totemId) {
        this.totemId = totemId;
        scoringTable = new ScoringTable();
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