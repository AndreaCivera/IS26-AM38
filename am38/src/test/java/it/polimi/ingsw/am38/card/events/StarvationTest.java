package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.card.characters.Artist;
import it.polimi.ingsw.am38.card.characters.Hunter;
import it.polimi.ingsw.am38.card.characters.Picker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StarvationTest extends BaseEventTest{

    @Test
    void applyWithEnoughFood_shouldSubtractRequiredFoodOnly(){
        Hunter firstHunter =  new Hunter(1, false);
        Hunter secondHunter = new Hunter(1,false);
        Artist artist = new Artist(1);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(5));

        Starvation starvation = new Starvation(2, -2);

        players.add(playerHand);
        starvation.apply(players, buildings);

        assertEquals(2,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNotEnoughFood_shouldSpendAllFoodAndSubtractPrestigePoints(){
        Hunter firstHunter =  new Hunter(1, false);
        Hunter secondHunter = new Hunter(1,false);
        Artist artist = new Artist(1);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        Starvation starvation = new Starvation(2, -2);
        players.add(playerHand);
        starvation.apply(players, buildings);

        assertEquals(0,scoringTable.getFoodPoints().getValue());
        assertEquals(-4,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithPicker_shouldApplyDiscountOfThreeFood(){
        Hunter hunter =  new Hunter(1, false);
        Artist artist = new Artist(1);
        Picker picker = new Picker(1);

        hunter.onDrawFromCardOnBoard(playerHand);
        artist.onDrawFromCardOnBoard(playerHand);
        picker.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(1));

        Starvation starvation = new Starvation(2, -2);
        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(1,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithPicker_shouldNotMakeRequiredFoodNegative(){
        Picker firstPicker = new Picker(1);
        Picker secondPicker = new Picker(1);

        firstPicker.onDrawFromCardOnBoard(playerHand);
        secondPicker.onDrawFromCardOnBoard(playerHand);

        scoringTable.addFoodPoints(new FoodPoint(3));

        Starvation starvation = new Starvation(2, -2);
        players.add(playerHand);

        starvation.apply(players, buildings);

        assertEquals(3,scoringTable.getFoodPoints().getValue());
        assertEquals(0,scoringTable.getPrestigePoints().getValue());
    }


}
