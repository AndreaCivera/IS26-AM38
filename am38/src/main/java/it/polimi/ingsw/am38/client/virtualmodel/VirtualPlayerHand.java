package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.board.playerHand.ModifierTable;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.board.playerHand.Totem;

public class VirtualPlayerHand {

    private final VirtualTotem totemId;
    private final VirtualScoringTable scoringTable;

    public VirtualPlayerHand(VirtualTotem totemId, VirtualScoringTable scoringTable) {
        this.totemId = totemId;
        this.scoringTable = scoringTable;
    }

    public VirtualTotem getTotem(){
        return totemId;
    }

    public VirtualScoringTable getScoringTable() {
        return scoringTable;
    }

    public VirtualModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

}
