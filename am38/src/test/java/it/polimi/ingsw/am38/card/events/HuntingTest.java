package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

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
}
