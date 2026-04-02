package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.card.characters.Artist;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CavePaintingTest extends BaseEventTest{

    @Test
    void applyWithNumOfArtistEqualToMaxArtistsForMalus_shouldSubstractPrestigePoints(){
        Artist artist = new Artist(1);

        artist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(1, 2, 3, 1, 2);
        players.add(playerHand);

        cavePainting.apply(players,buildings);

        assertEquals(1, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(-3, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNumOfArtistEqualToMinArtistsForBonus_shouldAddPrestigePoints(){
        Artist firstArtist = new Artist(1);
        Artist secondArtist = new Artist(1);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(1, 2, 3, 1, 2);
        players.add(playerHand);

        cavePainting.apply(players,buildings);
        assertEquals(2, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(4, scoringTable.getPrestigePoints().getValue());
    }

    @Test
    void applyWithNumOfArtistsGreaterThanMinArtistsForBonus_shouldMultiplyPrestigePoints(){
        Artist firstArtist = new Artist(1);
        Artist secondArtist = new Artist(1);
        Artist thirdArtist = new Artist(1);

        firstArtist.onDrawFromCardOnBoard(playerHand);
        secondArtist.onDrawFromCardOnBoard(playerHand);
        thirdArtist.onDrawFromCardOnBoard(playerHand);

        CavePainting cavePainting = new CavePainting(1, 2, 3, 1, 2);
        players.add(playerHand);

        cavePainting.apply(players,buildings);
        assertEquals(3, scoringTable.getNumOfCharacters(CharacterType.ARTIST));
        assertEquals(6, scoringTable.getPrestigePoints().getValue());
    }
}
