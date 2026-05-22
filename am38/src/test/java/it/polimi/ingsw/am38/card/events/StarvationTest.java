package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.model.card.events.Starvation;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnStarvation;
import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.card.characters.Picker;
import it.polimi.ingsw.am38.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.Test;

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
}
