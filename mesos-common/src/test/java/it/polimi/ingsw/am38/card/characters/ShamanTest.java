package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Shaman;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;


class ShamanTest extends BaseCharactersTest {

    @Test
    void shamanStars_settingAtStart(){
        assertEquals(0, modifierTable.get(ModifierKey.SHAMANSTARS));
    }

    @Test
    void onDrawFromCardOnBoard_shouldIncrementShamanCount(){
        Shaman shaman = new Shaman(1, 2, CardId.TEST_UNIT);

        shaman.onDrawFromCardOnBoard(playerHand);
        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.SHAMAN));
    }

    @Test
    void OnDrawFromCardOnBoard_shouldIncreaseShamanStarsModifier(){
        Shaman shaman = new Shaman(1, 2, CardId.TEST_UNIT);

        Integer starsBefore = modifierTable.get(ModifierKey.SHAMANSTARS);

        shaman.onDrawFromCardOnBoard(playerHand);

        assertEquals(starsBefore + 2, modifierTable.get(ModifierKey.SHAMANSTARS));
    }

    @Test
    void drawingMultipleShamans_shouldAccumulateReligionStars(){
        Shaman firstShaman =  new Shaman(1, 2, CardId.TEST_UNIT);
        Shaman secondShaman =  new Shaman(1, 3, CardId.TEST_UNIT);

        firstShaman.onDrawFromCardOnBoard(playerHand);
        secondShaman.onDrawFromCardOnBoard(playerHand);

        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.SHAMAN));
        assertEquals(5, modifierTable.get(ModifierKey.SHAMANSTARS));
    }
}