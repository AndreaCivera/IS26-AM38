package it.polimi.ingsw.am38.model.card.characters;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.CardId;

/**
 * Represents the Builder character card.
 * <p>
 * When drawn, this card increases the Builder counter, grants a building
 * discount, and improves the end-game bonus related to buildings.
 */
public class Builder extends Characters {
    private final FoodPoint buildingDiscountPoints;
    private final PrestigePoint prestigePointBonus;

    /**
     * Creates a new Builder character card.
     *
     * @param era the era in which the card belongs
     * @param buildingDiscountPoints the amount of food-point discount granted
     * @param prestigePointBonus the end-game prestige bonus to add
     * @param cardId the identifier of the card
     */
    public Builder(Integer era, FoodPoint buildingDiscountPoints, PrestigePoint prestigePointBonus, CardId cardId) {
        super(era, cardId);
        this.buildingDiscountPoints = buildingDiscountPoints;
        this.prestigePointBonus = prestigePointBonus;
    }

    /**
     * Applies the Builder effect when the card is drawn from the board.
     *
     * @param playerHand the player's hand whose scoring and modifier tables are updated
     */
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();
        ModifierTable modifierTable = playerHand.getModifierTable();

        scoringTable.incrementCharacters(CharacterType.BUILDER);

        Integer current = modifierTable.get(ModifierKey.BUILDERDISCOUNT);
        modifierTable.put(
                ModifierKey.BUILDERDISCOUNT,
                current + buildingDiscountPoints.getValue()
        );

        PrestigePoint currentEndGameBonus = modifierTable.get(ModifierKey.BUILDERSENDGAMEBONUS);
        currentEndGameBonus.add(prestigePointBonus);
        modifierTable.put(ModifierKey.BUILDERSENDGAMEBONUS, currentEndGameBonus);
    }
}
