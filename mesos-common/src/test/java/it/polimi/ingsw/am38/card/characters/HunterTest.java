package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class HunterTest extends BaseCharactersTest {

    @Test
    void onDrawFromCardOnBoard_shouldIncrementHunterCount(){
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
    }

    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainTrue_shouldAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, true, CardId.TEST_UNIT);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore+1, scoringTable.getFoodPoints().getValue());
    }

    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainFalse_shouldNotAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, false, CardId.TEST_UNIT);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore, scoringTable.getFoodPoints().getValue());
    }
}
