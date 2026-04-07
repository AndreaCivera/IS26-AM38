package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.card.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeckBuilderTest {

    DeckBuilder deckBuilder;
    DeckConfig deckConfigPlayDeck;
    DeckConfig deckConfigBuildingDeck;

    @BeforeEach
    void setUp() {

        deckConfigPlayDeck = new DeckConfig(2,1,DeckType.PLAYDECK);
        deckConfigBuildingDeck = new  DeckConfig(2,1,DeckType.BUILDINGDECK);

    }

    @Test
    void createDeck() {

        deckBuilder = new DeckBuilder();

        assertAll(
                () -> assertNotNull(deckBuilder.getMethodConfiguration().get(deckConfigPlayDeck)),
                () -> assertNotNull(deckBuilder.getMethodConfiguration().get(deckConfigBuildingDeck))
        );

    }

    @Test
    void getMethodConfiguration() {

        deckBuilder = new DeckBuilder();
        assertAll(
                () -> assertNotNull(deckBuilder.createDeck(deckConfigPlayDeck)),
                () -> assertNotNull(deckBuilder.createDeck(deckConfigBuildingDeck))
        );
    }
}