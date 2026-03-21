package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Builder extends CharacterCard {
    private final FoodPoint buildingDiscountPoints;

    private final PrestigePoint prestigePointBonus;

    public Builder(Integer era, FoodPoint buildingDiscountPoints, PrestigePoint prestigePointBonus) {
        super(era);
        this.buildingDiscountPoints = buildingDiscountPoints;
        this.prestigePointBonus = prestigePointBonus;
    }

    @Override
    public String showType() {
        return "Builder";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.addFoodDiscountPoints(buildingDiscountPoints);

        scoringTable.addPrestigePoints(prestigePointBonus);
    }
}
