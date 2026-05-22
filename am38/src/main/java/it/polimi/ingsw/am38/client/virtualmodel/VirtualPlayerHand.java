package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.CardId;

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

    public VirtualTotem getTotem() {
        return totem;
    }

    public VirtualScoringTable getScoringTable() {
        return scoringTable;
    }

    public VirtualModifierTable getModifierTable() {
        return scoringTable.getModifiers();
    }

    public void addCard(CardId cardId) {
        applyCard(cardId);
        playerCard.add(cardId);
    }

    private void applyCard(CardId cardId) {
        if (CardId.isCharacter(cardId)) {
            CharacterType type = CardId.getCharacterType(cardId);

            scoringTable.addCharacter(type);

            if (type == CharacterType.INVENTOR) {
                scoringTable.addInvention(CardId.getInvention(cardId));
            }
        }
    }

    public void addAllCards(List<CardId> cardIds) {
        if (cardIds == null || cardIds.isEmpty()) return;

        for (CardId cardId : cardIds) {
            applyCard(cardId);
        }

        playerCard.addAll(cardIds);
    }

    public void setScoringTable(VirtualScoringTable scoringTable) {
        this.scoringTable = scoringTable;
    }

    public VirtualScoringTable getVirtualScoringTable() {
        return scoringTable;
    }

    public int getBuildingDiscount() {
        int total = 0;

        for (CardId card : playerCard) {
            total += CardId.getBuilderPrestigePoint(card);
        }

        return total;
    }

    public List<CardId> getPlayerCard() {
        return playerCard;
    }
}