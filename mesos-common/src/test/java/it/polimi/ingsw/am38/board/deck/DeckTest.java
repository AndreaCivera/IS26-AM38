package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.board.deck.Deck;
import it.polimi.ingsw.am38.model.board.deck.DeckConfig;
import it.polimi.ingsw.am38.model.board.deck.DeckType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    @Test
    void constructor_shouldCreateDeckWithCorrectConfigAndCards() {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);

        assertNotNull(deck.getCardList());
        assertFalse(deck.getCardList().isEmpty());
        assertEquals(1, deck.getConfig().getEra());
        assertEquals(2, deck.getConfig().getNumOfPlayers());
        assertEquals(DeckType.PLAYDECK, deck.getConfig().getDeckType());
    }

    @Test
    void shuffle_shouldKeepSameCardsAndSameSize() {
        Deck deck = new Deck(2, 2, DeckType.PLAYDECK);

        List<Card> beforeShuffle = List.copyOf(deck.getCardList());
        int initialSize = deck.size();

        deck.shuffle();

        assertEquals(initialSize, deck.size());
        assertEquals(new HashSet<>(beforeShuffle), new HashSet<>(deck.getCardList()));
    }

    @Test
    void drawCard_shouldRemoveAndReturnFirstCard() throws NoValidEraException {
        Deck deck = new Deck(2, 2, DeckType.PLAYDECK);

        Card expectedFirstCard = deck.getCardList().getFirst();
        int initialSize = deck.size();

        Card drawnCard = deck.drawCard();

        assertSame(expectedFirstCard, drawnCard);
        assertEquals(initialSize - 1, deck.size());
        assertFalse(deck.getCardList().contains(expectedFirstCard));
    }

    @Test
    void drawCard_whenDeckIsEmpty_shouldThrowNoValidEraException() throws NoValidEraException {
        Deck deck = new Deck(1, 2, DeckType.BUILDINGDECK);

        while (deck.size() > 0) {
            deck.drawCard();
        }

        assertThrows(NoValidEraException.class, deck::drawCard);
    }

    @Test
    void size_shouldReturnCurrentDeckSize() throws NoValidEraException {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);

        int initialSize = deck.getCardList().size();

        assertEquals(initialSize, deck.size());

        deck.drawCard();

        assertEquals(initialSize - 1, deck.size());
    }

    @Test
    void getCurrentEra_shouldReturnConfigEra() {
        Deck deck = new Deck(2, 2, DeckType.PLAYDECK);

        assertEquals(2, deck.getCurrentEra());
    }

    @Test
    void nextEraDeck_fromEraOne_shouldMoveToEraTwoAndRebuildDeck() {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);
        List<Card> oldCards = List.copyOf(deck.getCardList());

        deck.nextEraDeck();

        assertEquals(2, deck.getConfig().getEra());
        assertEquals(2, deck.getCurrentEra());
        assertNotEquals(oldCards, deck.getCardList());
        assertFalse(deck.getCardList().isEmpty());
    }

    @Test
    void nextEraDeck_fromEraTwo_shouldMoveToEraThreeAndRebuildDeck() {
        Deck deck = new Deck(2, 2, DeckType.PLAYDECK);

        deck.nextEraDeck();

        assertEquals(3, deck.getConfig().getEra());
        assertEquals(3, deck.getCurrentEra());
        assertFalse(deck.getCardList().isEmpty());
    }

    @Test
    void nextEraDeck_fromEraThree_shouldStayInEraThreeAndRebuildDeck() {
        Deck deck = new Deck(3, 2, DeckType.PLAYDECK);

        deck.drawCard();

        int sizeAfterDraw = deck.size();

        deck.nextEraDeck();

        assertEquals(3, deck.getConfig().getEra());
        assertTrue(deck.size() > sizeAfterDraw);
    }

    @Test
    void nextEraDeck_shouldKeepSameNumOfPlayersAndDeckType() {
        Deck deck = new Deck(1, 4, DeckType.BUILDINGDECK);

        deck.nextEraDeck();

        assertEquals(4, deck.getConfig().getNumOfPlayers());
        assertEquals(DeckType.BUILDINGDECK, deck.getConfig().getDeckType());
        assertEquals(2, deck.getConfig().getEra());
    }

    @Test
    void getDeckBuilder_shouldReturnNotNullDeckBuilder() {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);

        assertNotNull(deck.getDeckBuilder());
    }

    @Test
    void getConfig_shouldReturnCurrentConfig() {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);

        DeckConfig config = deck.getConfig();

        assertEquals(1, config.getEra());
        assertEquals(2, config.getNumOfPlayers());
        assertEquals(DeckType.PLAYDECK, config.getDeckType());
    }

    @Test
    void getCardList_shouldReturnInternalCardList() {
        Deck deck = new Deck(1, 2, DeckType.PLAYDECK);

        assertSame(deck.getCardList(), deck.getCardList());
    }
}