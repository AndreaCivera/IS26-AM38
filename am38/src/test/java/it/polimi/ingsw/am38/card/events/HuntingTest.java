package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HuntingTest extends BaseEventTest{

    @Test
    void applyWithNoHunters_shouldNotAddFoodOrPrestigePoints(){
        Hunting hunting = new Hunting(1,1,1, CardId.TEST_UNIT);

        players.add(playerHand);


        int foodBefore = scoringTable.getFoodPoints().getValue();
        int prestigeBefore = scoringTable.getPrestigePoints().getValue();

        hunting.apply(players,buildings);

        assertEquals(foodBefore, scoringTable.getFoodPoints().getValue());
        assertEquals(prestigeBefore, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithOneHunter_shouldAddCorrectFoodAndPrestigePoints(){
        Hunter hunter = new Hunter(1,false, CardId.TEST_UNIT);
        hunter.onDrawFromCardOnBoard(playerHand);

        Hunting hunting = new Hunting(1,1,1, CardId.TEST_UNIT);
        players.add(playerHand);

        hunting.apply(players,buildings);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(1, scoringTable.getFoodPoints().getValue());
        assertEquals(1, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultipleHunters_shouldAddCorrectFoodAndPrestigePoints(){
        Hunter firstHunter = new Hunter(1,false, CardId.TEST_UNIT);
        Hunter secondHunter = new Hunter(2,false, CardId.TEST_UNIT);
        Hunter thirdHunter = new Hunter(3,false, CardId.TEST_UNIT);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        thirdHunter.onDrawFromCardOnBoard(playerHand);

        Hunting hunting = new Hunting(1,1,1,CardId.TEST_UNIT);
        players.add(playerHand);
        hunting.apply(players,buildings);

        assertEquals(3, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(3, scoringTable.getFoodPoints().getValue());
        assertEquals(3, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultiplePlayers_shouldApplyEffectToEachPlayerIndependently(){
        Hunter firstPlayerHunter = new Hunter(1,false,CardId.TEST_UNIT);
        Hunter secondPlayerHunter1 = new Hunter(1,false, CardId.TEST_UNIT);
        Hunter secondPlayerHunter2 = new Hunter(1,false, CardId.TEST_UNIT);

        firstPlayerHunter.onDrawFromCardOnBoard(playerHand);
        secondPlayerHunter1.onDrawFromCardOnBoard(secondPlayerHand);
        secondPlayerHunter2.onDrawFromCardOnBoard(secondPlayerHand);

        Hunting hunting = new Hunting(1,1,1, CardId.TEST_UNIT);
        players.add(playerHand);
        players.add(secondPlayerHand);

        hunting.apply(players,buildings);

        assertEquals(1,scoringTable.getFoodPoints().getValue());
        assertEquals(1,scoringTable.getPrestigePoints().getValue());

        assertEquals(2, secondScoringTable.getFoodPoints().getValue());
        assertEquals(2, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithBuildingOnHunting_shouldAddExtraFoodAndPrestigePoints(){
        Hunter firstHunter = new Hunter(1,false, CardId.TEST_UNIT);
        Hunter secondHunter = new Hunter(1,false, CardId.TEST_UNIT);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);

        BuildingOnHunting building = new BuildingOnHunting(
                2,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(0),
                CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2
        );

        building.onDraw(playerHand,noOpBuildingVisitor);
        buildings.add(building);

        Hunting hunting = new Hunting(1,1,1, CardId.TEST_UNIT);
        players.add(playerHand);

        hunting.apply(players,buildings);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(4, scoringTable.getFoodPoints().getValue());
        assertEquals(4, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyAddsFoodAndPrestigePerHunter() {
        PlayerHand p1 = new PlayerHand(new Totem("p1", ColorType.ORANGE, BigInteger.ONE));
        PlayerHand p2 = new PlayerHand(new Totem("p2", ColorType.CYAN, BigInteger.TEN));
        p1.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        p1.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        Hunting ev = new Hunting(1, 1, 1, CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1);
        ev.apply(List.of(p1, p2), List.of());
        assertEquals(2, p1.getScoringTable().getFoodPoints().getValue());
        assertEquals(2, p1.getScoringTable().getPrestigePoints().getValue());
        assertEquals(0, p2.getScoringTable().getFoodPoints().getValue());
        assertEquals(0, p2.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultiplePlayersAndNoHunters_shouldNotChangeAnyScore() {
        Hunting hunting = new Hunting(1, 2, 3, CardId.TEST_UNIT);

        players.add(playerHand);
        players.add(secondPlayerHand);

        hunting.apply(players, buildings);

        assertEquals(0, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());

        assertEquals(0, secondScoringTable.getFoodPoints().getValue());
        assertEquals(0, secondScoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithHuntingBuildingButNoHunters_shouldNotApplyBuildingBonus() {
        BuildingOnHunting building = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        building.onDraw(playerHand, noOpBuildingVisitor);
        buildings.add(building);

        Hunting hunting = new Hunting(1, 1, 1, CardId.TEST_UNIT);

        players.add(playerHand);

        hunting.apply(players, buildings);

        assertEquals(0, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultipleHuntingBuildings_shouldApplyAllBonuses() {
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);
        hunter.onDrawFromCardOnBoard(playerHand);

        BuildingOnHunting firstBuilding = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        BuildingOnHunting secondBuilding = new BuildingOnHunting(
                1,
                new PrestigePoint(0),
                BuildingEffectName.HUNTING_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        firstBuilding.onDraw(playerHand, noOpBuildingVisitor);
        secondBuilding.onDraw(playerHand, noOpBuildingVisitor);

        buildings.add(firstBuilding);
        buildings.add(secondBuilding);

        Hunting hunting = new Hunting(1, 1, 1, CardId.TEST_UNIT);

        players.add(playerHand);

        hunting.apply(players, buildings);

        assertEquals(3, scoringTable.getFoodPoints().getValue());
        assertEquals(3, scoringTable.getPrestigePoints().getValue());
    }
}
