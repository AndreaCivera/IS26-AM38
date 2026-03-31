package it.polimi.ingsw.am38.card.characters;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

public class HunterTest extends BaseCharacterTest{

    //Verifico che la pescata di un HUNTER incrementi il numero di HUNTER nella ScoringTable
    @Test
    void onDrawFromCardOnBoard_shouldIncrementHunterCount(){
        Hunter hunter = new Hunter(1, false);

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
    }
    //Verifico che la pescata di un HUNTER con ImmediateFoodGain settato a true incrementi i punti cibo nella ScoringTable
    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainTrue_shouldAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, true);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore+1, scoringTable.getFoodPoints().getValue());
    }
    //Verifico che la pescata di un HUNTER con ImmediateFoodGain settato a false non incrementi i punti cibo nella ScoringTable
    @Test
    void onDrawFromCardOnBoard_withImmediateFoodGainFalse_shouldNotAddOneFoodPoint(){
        Hunter hunter = new Hunter(1, false);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        hunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore, scoringTable.getFoodPoints().getValue());
    }
    //Verifico che la pescata di due HUNTERS accumuli i punti cibo correttamente nella ScoringTable
    @Test
    void drawingMultipleHunters_shouldAccumulateCountAndFoodPoints(){
        Hunter firstHunter = new Hunter(1, false);
        Hunter secondHunter = new Hunter(2, true);

        int foodBefore = scoringTable.getFoodPoints().getValue();

        firstHunter.onDrawFromCardOnBoard(playerHand);
        secondHunter.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.HUNTER));
        assertEquals(foodBefore+1, scoringTable.getFoodPoints().getValue());
    }
    //Verifico la corretta esportazione degli attributi di HUNTER
    @Test
    void buildAttributesMap_shouldContainCorrectHunterAttributes() {
        Hunter hunter = new Hunter(1, true);

        Map<String, Object> attributes = hunter.buildAttributesMap();

        assertEquals("CharacterCard", attributes.get("CardType"));
        assertEquals("Hunter", attributes.get("Character"));
        assertEquals(Boolean.TRUE, attributes.get("immediateFoodGain"));
    }
}
