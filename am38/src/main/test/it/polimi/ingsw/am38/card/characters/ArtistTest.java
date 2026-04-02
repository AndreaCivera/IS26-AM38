package it.polimi.ingsw.am38.card.characters;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArtistTest extends BaseCharacterTest{

    @Test
    void onDrawFromCardOnBoard_shouldIncrementArtistCount(){
        Artist artist = new Artist(1);

        artist.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
    }
}
