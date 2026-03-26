package it.polimi.ingsw.am38.card.characters.testCharacter;

import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.characters.Shaman;
import it.polimi.ingsw.am38.utilities.testingMethods.TestGeneratorProp;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ShamanTest {

    /*@Test
    void onDrawFromCardOnBoard() {
        Shaman shaman = new Shaman(1,2);
        PlayerHand test = TestGeneratorProp.createTestPlayerHand();

        shaman.onDrawFromCardOnBoard(test);

        ScoringTable table = test.getScoringTable();

        assert(table.getShamanStars() == 2 && table.getNumOfCharacters(CharacterType.SHAMAN) == 1);
    }

    @Test
    void getAttributes(){
        Shaman shaman = new Shaman(1,2);

        System.out.println(shaman.getAttributes());
        assert(true);
    }*/

    @Test
    void onDraw_multipleTimes {
        Shaman shaman = new Shaman(1, 2);
        PlayerHand test = TestGeneratorProp.createTestPlayerHand();

        shaman.onDrawFromCardOnBoard(test);
        shaman.onDrawFromCardOnBoard(test);

        ScoringTable table = test.getScoringTable();

        assertEquals(4, table.getModifierTable());
        assertEquals(2, table.getNumOfCharacters(CharacterType.SHAMAN));
    }
}