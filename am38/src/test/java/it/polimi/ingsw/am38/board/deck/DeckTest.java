package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.card.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DeckTest {

    Deck deck;
    DeckConfig config;
    List<Card> cardList;
    DeckBuilder deckBuilder;

    @BeforeEach
    void setUp() {
        deck = new Deck(2, 2, DeckType.PLAYDECK);
        config = new DeckConfig(2,2, DeckType.PLAYDECK);
        deckBuilder = new DeckBuilder();
        cardList = deckBuilder.createDeck(config);
    }

    @Test
    void create(){

        assertNotNull( deck.getCardList() );

    }

    @Test
    void shuffle(){

        List<Card> cL = List.copyOf(deck.getCardList());
        deck.shuffle();

        assertEquals(new HashSet<>(cL), new HashSet<>(deck.getCardList()));

    }


    @Test
    void drawCard() {


        cardList.removeFirst();
        deck.drawCard();

        Iterator<?> it2 = deck.getCardList().iterator();

        boolean sameClasses = cardList.stream()
                .allMatch(e -> e.getClass().equals(it2.next().getClass()));

        assertTrue(sameClasses);


    }

    @Test
    void size() {

        assertEquals( cardList.size(), deck.size());

    }

    @Test
    void getCurrentEra() {

        assertEquals(2, deck.getCurrentEra());

    }

    @Test
    void nextEraDeckValid() {

        deck.nextEraDeck();
        assertEquals(3, deck.getConfig().getEra());

    }
    @Test
    void nextEraDeckInvalid() {

        deck = new Deck(3,2,DeckType.PLAYDECK);
        deck.nextEraDeck();
        assertEquals(3, deck.getConfig().getEra());

    }

    @Test
    void getCardList() {

        assertEquals(cardList, deck.getCardList());

    }

    @Test
    void getDeckBuilder(){

        assertNotNull(deck.getDeckBuilder());

    }

}