package it.polimi.ingsw.am38.board.deck;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeckConfigTest {

    DeckConfig deckConfigPlayDeck;
    DeckConfig deckConfigBuildingDeck;

    @BeforeEach
    void setUp() {
        deckConfigPlayDeck = new DeckConfig(2,1,DeckType.PLAYDECK);
        deckConfigBuildingDeck = new  DeckConfig(2,1,DeckType.BUILDINGDECK);
    }


    @Test
    void getNumOfPlayers() {
        assertEquals(2,deckConfigPlayDeck.getNumOfPlayers());
    }

    @Test
    void getEra() {
        assertEquals(1,deckConfigPlayDeck.getEra());
    }

    @Test
    void getDeckType() {
        assertAll(
                () -> assertEquals(DeckType.PLAYDECK, deckConfigPlayDeck.getDeckType()),
                () -> assertEquals(DeckType.BUILDINGDECK, deckConfigBuildingDeck.getDeckType())
        );
    }

    @Test
    void testHashCode() {
        assertEquals(deckConfigPlayDeck.hashCode(), deckConfigPlayDeck.hashCode());
    }

    @Test
    void testEquals_sameObject() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);
        assertEquals(config, config); // same object -> true
    }

    @Test
    void testEquals_differentNumOfPlayers() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(3, 1, DeckType.PLAYDECK);
        assertNotEquals(config1, config2); // numOfPlayers differs -> false
    }

    @Test
    void testEquals_differentEra() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(2, 2, DeckType.PLAYDECK);
        assertNotEquals(config1, config2); // era differs -> false
    }

    @Test
    void testEquals_differentDeckType() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(2, 1, DeckType.BUILDINGDECK);
        assertNotEquals(config1, config2); // deckType differs -> false
    }

    @Test
    void testEquals_null() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);
        assertNotEquals(config, null); // must not be equal to null
    }

    @Test
    void testEquals_differentClass() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);
        String notAConfig = "not a config";
        assertNotEquals(config, notAConfig); // object of different classes -> false
    }
}