package it.polimi.ingsw.am38.card.charactercard;

import it.polimi.ingsw.am38.board.*;

public class Builder extends CharacterCard {
    private final int buildingDiscountPoints;

    public Builder(int era, int prestigePoints, int buildingDiscountPoints) {
        super(era, prestigePoints);

        this.buildingDiscountPoints = buildingDiscountPoints;
    }

    public Builder() {
        super();
        this.buildingDiscountPoints = 0;
    }

        public int getBuildingDiscountPoints() {
        return buildingDiscountPoints;
    }

    @Override
    public String showType() {
        return "Builder";
    }
    @Override
    public void onDrawFromCardOnBoard(PlayerHand playerHand) {
        ScoringTable scoringTable = playerHand.getScoringTable();

        scoringTable.incrementCharacters(showType());
        scoringTable.getBuildingDiscountPoints(buildingDiscountPoints);
    }
    @Override
    public void onGameEnd(PlayerHand playerHand) {
        playerHand.getScoringTable().setPrestigePoints(getPrestigePoints());
    }
}
