package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Picker;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PickerTest extends BaseCharactersTest {

    @Test
    void onDrawFromCardOnBoard_shouldIncrementPickerCount(){
        Picker picker = new Picker(1, CardId.TEST_UNIT);

        picker.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.PICKER));
    }
}
