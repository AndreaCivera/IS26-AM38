package it.polimi.ingsw.am38.card.characters;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PickerTest extends BaseCharactersTest {

    @Test
    void onDrawFromCardOnBoard_shouldIncrementPickerCount(){
        Picker picker = new Picker(1);

        picker.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.PICKER));
    }
}
