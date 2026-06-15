package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the virtual hand of a player on the client side.
 * <p>
 * This class stores the player's totem, scoring table and owned cards.
 * When cards are added, their effects on the scoring table are applied when
 * relevant.
 */
public class VirtualPlayerHand {

    /**
     * Totem associated with this player hand.
     */
    private final VirtualTotem totem;

    /**
     * Scoring table associated with this player hand.
     */
    private VirtualScoringTable scoringTable;

    /**
     * Cards currently owned by the player.
     */
    private final List<CardId> playerCard = new ArrayList<>();

    /**
     * Creates a new virtual player hand.
     *
     * @param totemId the virtual totem associated with the player
     * @param scoringTable the scoring table associated with the player
     */
    public VirtualPlayerHand(VirtualTotem totemId, VirtualScoringTable scoringTable) {
        this.totem = totemId;
        this.scoringTable = scoringTable;
    }

    /**
     * Returns the virtual totem associated with this player hand.
     *
     * @return the player's virtual totem
     */
    public VirtualTotem getTotem() {
        return totem;
    }

    /**
     * Returns the scoring table associated with this player hand.
     *
     * @return the player's scoring table
     */
    public VirtualScoringTable getScoringTable() {
        return scoringTable;
    }

    /**
     * Adds a card to the player hand and applies its effects when relevant.
     *
     * @param cardId the card identifier to add
     */
    public void addCard(CardId cardId) {
        applyCard(cardId);
        playerCard.add(cardId);
    }

    /**
     * Applies the effects of a card to the scoring table.
     * <p>
     * Character cards increase the corresponding character counter. Inventor
     * cards also increase the corresponding invention counter.
     *
     * @param cardId the card identifier whose effects are applied
     */
    private void applyCard(CardId cardId) {
        if (CardId.isCharacter(cardId)) {
            CharacterType type = CardId.getCharacterType(cardId);

            scoringTable.addCharacter(type);

            if (type == CharacterType.INVENTOR) {
                scoringTable.addInvention(CardId.getInvention(cardId));
            }
        }
    }

    /**
     * Adds multiple cards to the player hand and applies their effects when relevant.
     * <p>
     * If the list is {@code null} or empty, no operation is performed.
     *
     * @param cardIds the card identifiers to add
     */
    public void addAllCards(List<CardId> cardIds) {
        if (cardIds == null || cardIds.isEmpty()) return;

        for (CardId cardId : cardIds) {
            applyCard(cardId);
        }

        playerCard.addAll(cardIds);
    }

    /**
     * Sets the scoring table associated with this player hand.
     *
     * @param scoringTable the new scoring table
     */
    public void setScoringTable(VirtualScoringTable scoringTable) {
        this.scoringTable = scoringTable;
    }

    /**
     * Returns the scoring table associated with this player hand.
     *
     * @return the player's scoring table
     */
    public VirtualScoringTable getVirtualScoringTable() {
        return scoringTable;
    }

    /**
     * Returns the cards currently owned by the player.
     *
     * @return the list of owned card identifiers
     */
    public List<CardId> getPlayerCard() {
        return playerCard;
    }

    public Boolean hasExtraCard() {
        return playerCard.stream().anyMatch(CardId::isExtraCard);
    }
}
