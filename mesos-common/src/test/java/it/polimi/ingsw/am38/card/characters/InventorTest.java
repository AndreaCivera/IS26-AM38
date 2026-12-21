package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Inventor;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InventorTest extends BaseCharactersTest {

    @Test
    void isInventor_shouldStartAsFalse(){
        assertEquals(false, modifierTable.get(ModifierKey.ISINVENTOR));
    }

    @Test
    void onDrawFromCardOnBoard_shouldSetInventorToTrue(){
        Inventor inventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);

        inventor.onDrawFromCardOnBoard(playerHand);

        assertTrue(modifierTable.get(ModifierKey.ISINVENTOR));
    }

    @Test
    void onDrawFromCardOnBoard_shouldIncrementInventorCount(){
        Inventor inventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);

        inventor.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.INVENTOR));
    }

    @Test
    void onDrawFromCardOnBoard_shouldRegisterInventionSymbol(){
        Inventor inventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);

        inventor.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfInventions(Invention.NAVIGATION));
    }

    @Test
    void drawingInventorsWithDifferentInventionSymbols_shouldRegisterCorrectlyInventionSymbols(){
        Inventor firstInventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);
        Inventor secondInventor = new Inventor(2, Invention.BAKERY, CardId.TEST_UNIT);

        firstInventor.onDrawFromCardOnBoard(playerHand);
        secondInventor.onDrawFromCardOnBoard(playerHand);

        assertTrue(modifierTable.get(ModifierKey.ISINVENTOR));
        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.INVENTOR));
        assertEquals(1, scoringTable.getNumOfInventions(Invention.NAVIGATION));
        assertEquals(1, scoringTable.getNumOfInventions(Invention.BAKERY));
    }

    @Test
    void drawingTwoInventorsWithSameInventionSymbols_shouldRegisterCorrectlyInventionSymbols(){
        Inventor firstInventor = new Inventor(1, Invention.NAVIGATION, CardId.TEST_UNIT);
        Inventor secondInventor = new Inventor(2, Invention.NAVIGATION, CardId.TEST_UNIT);

        firstInventor.onDrawFromCardOnBoard(playerHand);
        secondInventor.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.INVENTOR));
        assertEquals(2, scoringTable.getNumOfInventions(Invention.NAVIGATION));
    }
}
