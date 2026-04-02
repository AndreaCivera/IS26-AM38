package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.characters.Hunter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class HuntingTest extends BaseEventTest{

    @Test
    void applyWithNoHunters_shouldNotAddFoodOrPrestigePoints(){
        Hunting hunting = new Hunting(1,1,1);

        players.add(playerHand);

        int foodBefore = scoringTable.getFoodPoints().getValue();
        int prestigeBefore = scoringTable.getPrestigePoints().getValue();

        hunting.apply(players,buildings);
        
        assertEquals(foodBefore, scoringTable.getFoodPoints().getValue());
        assertEquals(prestigeBefore, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithOneHunter_shouldAddCorrectFoodAndPrestigePoints(){
        Hunter hunter = new Hunter(1,false);
        hunter.onDrawFromCardOnBoard(playerHand);

        Hunting hunting = new Hunting(1,1,1);
        players.add(playerHand);

        hunting.apply(players,buildings);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(1, scoringTable.getFoodPoints().getValue());
        assertEquals(1, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultipleHunters_shouldAddCorrectFoodAndPrestigePoints(){
        Hunter firstHunter = new Hunter(1,false);
        Hunter secondHunter = new Hunter(2,false);
        Hunter thirdHunter = new Hunter(3,false);

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);
        thirdHunter.onDrawFromCardOnBoard(playerHand);

        Hunting hunting = new Hunting(1,1,1);
        players.add(playerHand);
        hunting.apply(players,buildings);

        assertEquals(3, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(3, scoringTable.getFoodPoints().getValue());
        assertEquals(3, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithMultiplePlayers_shouldApplyEffectToEachPlayerIndependently(){
        Hunter firstPlayerHunter = new Hunter(1,false);
        Hunter secondPlayerHunter1 = new Hunter(1,false);
        Hunter secondPlayerHunter2 = new Hunter(1,false);

        firstPlayerHunter.onDrawFromCardOnBoard(playerHand);
        secondPlayerHunter1.onDrawFromCardOnBoard(playerHand);
        secondPlayerHunter2.onDrawFromCardOnBoard(playerHand);

        Hunting hunting = new Hunting(1,1,1);
        players.add(playerHand);
        players.add(secondPlayerHand);

        hunting.apply(players,buildings);

        assertEquals(1,scoringTable.getFoodPoints().getValue());
        assertEquals(1,scoringTable.getPrestigePoints().getValue());

        assertEquals(2, secondScoringTable.getFoodPoints().getValue());
        assertEquals(2, secondScoringTable.getPrestigePoints().getValue());
    }
}
