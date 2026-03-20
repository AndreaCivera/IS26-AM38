package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Builder extends CharacterCard {
    private final FoodPoint buildingDiscountPoints;

    public Builder(Integer era, FoodPoint buildingDiscountPoints) {
        super(era);
        this.buildingDiscountPoints = buildingDiscountPoints;
    }

    @Override
    public String showType() {
        return "Builder";
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters("Builder");
        scoringTable.addFoodDiscountPoints(buildingDiscountPoints);
    }
}
