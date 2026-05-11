package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.List;

public class VirtualPlayerHand {

    private final VirtualTotem totem;
    private VirtualScoringTable scoringTable;
    private final List<CardId> playerCard = new ArrayList<>();

    public VirtualPlayerHand(VirtualTotem totemId, VirtualScoringTable scoringTable) {
        this.totem = totemId;
        this.scoringTable = scoringTable;
    }

    public VirtualTotem getTotem(){
        return totem;
    }

    public VirtualScoringTable getScoringTable() {
        return scoringTable;
    }

    public VirtualModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

    public void addCard(CardId cardId){
        playerCard.add(cardId);
    }

    public void addAllCard(List<CardId> cardIds){
        playerCard.addAll(cardIds);
    }

    public void setScoringTable(VirtualScoringTable scoringTable) {
        this.scoringTable = scoringTable;
    }
}
