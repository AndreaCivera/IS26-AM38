package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.board.deck.DeckBuilder;
import it.polimi.ingsw.am38.model.board.deck.DeckConfig;
import it.polimi.ingsw.am38.model.board.deck.DeckCreateMethod;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DeckBuilderTest {

    private DeckBuilder deckBuilder;

    @BeforeEach
    void setUp() {
        deckBuilder = new DeckBuilder();
    }

    @Test
    void constructor_shouldCreateAllValidDeckConfigurations() {
        Map<DeckConfig, DeckCreateMethod> configurations = deckBuilder.getMethodConfiguration();

        assertNotNull(configurations);
        assertEquals(24, configurations.size());

        for (DeckType deckType : DeckType.values()) {
            for (int players = 2; players <= 5; players++) {
                for (int era = 1; era <= 3; era++) {
                    assertNotNull(
                            configurations.get(new DeckConfig(players, era, deckType)),
                            "Missing config: players=" + players + ", era=" + era + ", type=" + deckType
                    );
                }
            }
        }
    }

    @Test
    void createDeck_withAllValidPlayDeckConfigurations_shouldReturnNonEmptyDeck() {
        for (int players = 2; players <= 5; players++) {
            for (int era = 1; era <= 3; era++) {
                List<Card> deck = deckBuilder.createDeck(
                        new DeckConfig(players, era, DeckType.PLAYDECK)
                );

                assertNotNull(deck);
                assertFalse(deck.isEmpty());
            }
        }
    }

    @Test
    void createDeck_withBuildingDeckEra1_shouldReturnCorrectSize() {
        assertEquals(1, deckBuilder.createDeck(new DeckConfig(2, 1, DeckType.BUILDINGDECK)).size());
        assertEquals(2, deckBuilder.createDeck(new DeckConfig(3, 1, DeckType.BUILDINGDECK)).size());
        assertEquals(2, deckBuilder.createDeck(new DeckConfig(4, 1, DeckType.BUILDINGDECK)).size());
        assertEquals(2, deckBuilder.createDeck(new DeckConfig(5, 1, DeckType.BUILDINGDECK)).size());
    }

    @Test
    void createDeck_withBuildingDeckEra2_shouldReturnCorrectSize() {
        assertEquals(2, deckBuilder.createDeck(new DeckConfig(2, 2, DeckType.BUILDINGDECK)).size());
        assertEquals(2, deckBuilder.createDeck(new DeckConfig(3, 2, DeckType.BUILDINGDECK)).size());
        assertEquals(3, deckBuilder.createDeck(new DeckConfig(4, 2, DeckType.BUILDINGDECK)).size());
        assertEquals(3, deckBuilder.createDeck(new DeckConfig(5, 2, DeckType.BUILDINGDECK)).size());
    }

    @Test
    void createDeck_withBuildingDeckEra3_shouldReturnCorrectSize() {
        assertEquals(3, deckBuilder.createDeck(new DeckConfig(2, 3, DeckType.BUILDINGDECK)).size());
        assertEquals(4, deckBuilder.createDeck(new DeckConfig(3, 3, DeckType.BUILDINGDECK)).size());
        assertEquals(4, deckBuilder.createDeck(new DeckConfig(4, 3, DeckType.BUILDINGDECK)).size());
        assertEquals(5, deckBuilder.createDeck(new DeckConfig(5, 3, DeckType.BUILDINGDECK)).size());
    }

    @Test
    void createDeck_withInvalidConfiguration_shouldThrowNullPointerException() {
        DeckConfig invalidConfig = new DeckConfig(1, 1, DeckType.PLAYDECK);

        assertThrows(NullPointerException.class, () -> deckBuilder.createDeck(invalidConfig));
    }

    @Test
    void getMethodConfiguration_shouldReturnSameMapInstance() {
        assertSame(deckBuilder.getMethodConfiguration(), deckBuilder.getMethodConfiguration());
    }
}