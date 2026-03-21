package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

import java.util.Map;

public class Builder extends CharacterCard {
    private final FoodPoint buildingDiscountPoints;
    private final PrestigePoint prestigePointBonus;

    public Builder(Integer era, FoodPoint buildingDiscountPoints, PrestigePoint prestigePointBonus) {
        super(era);
        this.buildingDiscountPoints = buildingDiscountPoints;
        this.prestigePointBonus = prestigePointBonus;
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Character", "Builder");
        attributes.put("buildingDiscountPoints",buildingDiscountPoints.getValue());
        attributes.put("prestigePointBonus",prestigePointBonus.getValue());

        return attributes;
    }

    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(CharacterType.BUILDER);
        scoringTable.addFoodDiscountPoints(buildingDiscountPoints);

        scoringTable.addPrestigePoints(prestigePointBonus);
    }
}
