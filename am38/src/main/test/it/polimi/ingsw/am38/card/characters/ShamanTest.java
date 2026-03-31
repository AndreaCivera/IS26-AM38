package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.Map;

class ShamanTest extends BaseCharacterTest{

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

    //verifico che SHAMANSTARS sia inizializzato a 0
    @Test
    void shamanStars_settingAtStart(){
        assertEquals(0, modifierTable.get(ModifierKey.SHAMANSTARS));
    }
    //Verifico che la pescata di uno SHAMAN incrementi correttamente il contatore nella ScoringTable
    @Test
    void onDrawFromCardOnBoard_shouldIncrementShamanCount(){
        Shaman shaman = new Shaman(1, 2);

        shaman.onDrawFromCardOnBoard(playerHand);
        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.SHAMAN));
    }
    //Verifico che la pescata di uno SHAMAN incrementi SHAMANSTARS
    @Test
    void OnDrawFromCardOnBoard_shouldIncreaseShamanStarsModifier(){
        Shaman shaman = new Shaman(1, 2);

        Integer starsBefore = modifierTable.get(ModifierKey.SHAMANSTARS);

        shaman.onDrawFromCardOnBoard(playerHand);

        assertEquals(starsBefore + 2, modifierTable.get(ModifierKey.SHAMANSTARS));
    }
    //Verifico che il numero di SHAMAN e quello di SHAMANSTARS si accumulino correttamente
    @Test
    void drawingMultipleShamans_shouldAccumulateReligionStars(){
        Shaman firstShaman =  new Shaman(1, 2);
        Shaman secondShaman =  new Shaman(1, 3);

        firstShaman.onDrawFromCardOnBoard(playerHand);
        secondShaman.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.SHAMAN));
        assertEquals(5, modifierTable.get(ModifierKey.SHAMANSTARS));
    }
    //Verifico la corretta esportazione degli attributi dello SHAMAN
    @Test
    void buildAttributesMap_shouldContainCorrectShamanAttributes(){
        Shaman shaman = new Shaman(1, 3);

        Map<String, Object> attributes = shaman.buildAttributesMap();

        assertEquals("CharacterCard", attributes.get("CardType"));
        assertEquals("Shaman", attributes.get("Character"));
        assertEquals(3, attributes.get("religionStar"));

    }
}