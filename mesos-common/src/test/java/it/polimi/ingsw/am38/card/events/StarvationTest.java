package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.characters.*;
import it.polimi.ingsw.am38.model.card.events.Starvation;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnStarvation;
import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StarvationTest extends BaseEventTest{

    @Test
    void applyWithEnoughFood_shouldSubtractRequiredFoodOnly(){
        Hunter firstHunter =  new Hunter(1, false, CardId.TEST_UNIT);
        Hunter secondHunter = new Hunter(1,false, CardId.TEST_UNIT);
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(5));

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);

        players.add(playerHand);
        starvation.apply(players, buildings);

        assertEquals(2,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNotEnoughFood_shouldSpendAllFoodAndSubtractPrestigePoints(){
        Hunter firstHunter =  new Hunter(1, false, CardId.TEST_UNIT);
        Hunter secondHunter = new Hunter(1,false, CardId.TEST_UNIT);
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);
        players.add(playerHand);
        starvation.apply(players, buildings);

        assertEquals(0,scoringTable.getFoodPoints().getValue());
        assertEquals(-4,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithPicker_shouldApplyDiscountOfThreeFood(){
        Hunter hunter =  new Hunter(1, false,CardId.TEST_UNIT);
        Artist artist = new Artist(1, CardId.TEST_UNIT);
        Picker picker = new Picker(1, CardId.TEST_UNIT);

        hunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);
        picker.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);
        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(1,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithPicker_shouldNotMakeRequiredFoodNegative(){
        Picker firstPicker = new Picker(1, CardId.TEST_UNIT);
        Picker secondPicker = new Picker(1, CardId.TEST_UNIT);

        firstPicker.onDrawFromCardOnBoard(playerHand);
        secondPicker.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(3));

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);
        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(3,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }
    @Test
    void applyWithArtistCounterStarvationBuilding_shouldReduceRequiredFood() throws NotEnoughFoodException {
        Artist firstArtist = new Artist(1, CardId.TEST_UNIT);
        Artist secondArtist = new Artist(1, CardId.TEST_UNIT);
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);
        hunter.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        BuildingOnStarvation building = new BuildingOnStarvation(
                1,
                new PrestigePoint(0),
                BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                new FoodPoint(0),
                CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3
        );
        building.onDraw(playerHand, noOpBuildingVisitor);
        buildings.add(building);

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);

        players.add(playerHand);
        starvation.apply(players, buildings);

        assertEquals(0,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }
    @Test
    void applyWithInventorCounterStarvationBuilding_shouldReduceRequiredFood() throws NotEnoughFoodException {
        Inventor firstInventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);
        Inventor secondInventor = new Inventor(1, Invention.BAKERY, CardId.TEST_UNIT);
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);

        firstInventor.onDrawFromCardOnBoard(playerHand);
        secondInventor.onDrawFromCardOnBoard(playerHand);
        hunter.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        BuildingOnStarvation building = new BuildingOnStarvation(
                2,
                new PrestigePoint(0),
                BuildingEffectName.INVENTOR_COUNTER_STARVATION_EVENT,
                new FoodPoint(0),
                CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4
        );

        building.onDraw(playerHand, noOpBuildingVisitor);
        buildings.add(building);

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);
        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(0, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void differentFoodScenarios() {
        PlayerHand pEnough = new PlayerHand(new Totem("A", ColorType.WHITE, BigInteger.ONE));
        PlayerHand pNotEnough = new PlayerHand(new Totem("B", ColorType.BLACK, BigInteger.TEN));
        pEnough.getScoringTable().addFoodPoints(new FoodPoint(5));
        pEnough.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        pNotEnough.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        pNotEnough.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        Starvation ev = new Starvation(1, -1, CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1);
        ev.apply(List.of(pEnough, pNotEnough), List.of());
        assertEquals(4, pEnough.getScoringTable().getFoodPoints().getValue());
        assertEquals(-2, pNotEnough.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void applyWithNoCharacters_shouldNotSpendFoodOrPrestige() {
        scoringTable.addFoodPoints(new FoodPoint(5));

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);

        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(5, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNotEnoughFood_shouldUseCustomPrestigeMalusPerMissingFood() {
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        hunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        Starvation starvation = new Starvation(3, -5, CardId.TEST_UNIT);

        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(0, scoringTable.getFoodPoints().getValue());
        assertEquals(-5, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithPickerCounterStarvationBuilding_shouldApplyPickerCounterEffect() throws NotEnoughFoodException {
        Picker picker = new Picker(1, CardId.TEST_UNIT);
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);

        picker.onDrawFromCardOnBoard(playerHand);
        hunter.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        BuildingOnStarvation building = new BuildingOnStarvation(
                1,
                new PrestigePoint(0),
                BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT,
                new FoodPoint(0),
                CardId.TEST_UNIT
        );

        building.onDraw(playerHand, noOpBuildingVisitor);
        buildings.add(building);

        Starvation starvation = new Starvation(2, -2, CardId.TEST_UNIT);

        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(2, scoringTable.getFoodPoints().getValue());
        assertEquals(0, scoringTable.getPrestigePoints().getValue());
    }
}
