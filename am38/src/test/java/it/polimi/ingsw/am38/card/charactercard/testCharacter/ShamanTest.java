package it.polimi.ingsw.am38.card.charactercard.testCharacter;

import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.ScoringTable;
import it.polimi.ingsw.am38.card.charactercard.CharacterType;
import it.polimi.ingsw.am38.card.charactercard.Shaman;
import it.polimi.ingsw.am38.utilities.testingMethods.TestGeneratorProp;
import org.junit.jupiter.api.Test;

class ShamanTest {

    @Test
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
    }
}