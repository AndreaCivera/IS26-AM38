package it.polimi.ingsw.am38.card.characters;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

public class HunterTest extends BaseCharacterTest{

    @Test
    void onDrawFromCardOnBoard_shouldIncrementHunterCount(){
        Hunter hunter = new Hunter(1, false);

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
    }

    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainTrue_shouldAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, true);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore+1, scoringTable.getFoodPoints().getValue());
    }

    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainFalse_shouldNotAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, false);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore, scoringTable.getFoodPoints().getValue());
    }
}
