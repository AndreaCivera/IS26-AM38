package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.model.board.deck.DeckConfig;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeckConfigTest {

    @Test
    void getters_shouldReturnConstructorValues() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertEquals(2, config.getNumOfPlayers());
        assertEquals(1, config.getEra());
        assertEquals(DeckType.PLAYDECK, config.getDeckType());
    }

    @Test
    void equals_withSameObject_shouldReturnTrue() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertEquals(config, config);
    }

    @Test
    void equals_withEquivalentObject_shouldReturnTrue() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertEquals(config1, config2);
        assertEquals(config1.hashCode(), config2.hashCode());
    }

    @Test
    void equals_withDifferentNumOfPlayers_shouldReturnFalse() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(3, 1, DeckType.PLAYDECK);

        assertNotEquals(config1, config2);
    }

    @Test
    void equals_withDifferentEra_shouldReturnFalse() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(2, 2, DeckType.PLAYDECK);

        assertNotEquals(config1, config2);
    }

    @Test
    void equals_withDifferentDeckType_shouldReturnFalse() {
        DeckConfig config1 = new DeckConfig(2, 1, DeckType.PLAYDECK);
        DeckConfig config2 = new DeckConfig(2, 1, DeckType.BUILDINGDECK);

        assertNotEquals(config1, config2);
    }

    @Test
    void equals_withNull_shouldReturnFalse() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertNotEquals(null, config);
    }

    @Test
    void equals_withDifferentClass_shouldReturnFalse() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertNotEquals("not a config", config);
    }

    @Test
    void hashCode_shouldBeStable() {
        DeckConfig config = new DeckConfig(2, 1, DeckType.PLAYDECK);

        assertEquals(config.hashCode(), config.hashCode());
    }
}