package it.polimi.ingsw.am38.card.characters;

import it.polimi.ingsw.am38.model.card.characters.Artist;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.CardId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArtistTest extends BaseCharactersTest {

    @Test
    void onDrawFromCardOnBoard_shouldIncrementArtistCount(){
        Artist artist = new Artist(1, CardId.TEST_UNIT);

        artist.onDrawFromCardOnBoard(playerHand);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
    }

}