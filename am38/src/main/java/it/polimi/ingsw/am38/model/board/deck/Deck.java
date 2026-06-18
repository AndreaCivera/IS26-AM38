package it.polimi.ingsw.am38.model.board.deck;

import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.card.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


/**
 * Represents a deck of cards used in the game.
 * <p>
 * A deck is initialized according to a specific era, number of players,
 * and deck type. It supports card creation through {@link DeckBuilder},
 * shuffling, drawing cards, and advancing to the next era.
 * </p>
 */
public class Deck {

    /**
     * The list of cards currently contained in the deck.
     */
    private List<Card> cardList;

    /**
     * The configuration used to build the deck.
     */
    private DeckConfig config;

    /**
     * The builder responsible for creating deck contents.
     */
    private final DeckBuilder deckBuilder;

    /**
     * Creates a new deck using the specified era, number of players, and deck type.
     *
     * @param era the starting era of the deck
     * @param numOfPlayer the number of players for which the deck is created
     * @param deckType the type of deck to create
     */
    public Deck(Integer era, Integer numOfPlayer, DeckType deckType) {
        config = new DeckConfig(numOfPlayer, era, deckType);
        deckBuilder = new DeckBuilder();
        cardList = deckBuilder.createDeck(config);
    }

    /**
     * Rearranges the cards in the deck.
     * <p>
     * Non-final cards are shuffled randomly, while final cards are kept at the
     * end of the deck. Among final cards, cards whose identifier contains
     * {@code SHAMANIC_RITUAL} are placed before the other final cards.
     * </p>
     */
    public void shuffle() {
        List<Card> normalCards = new ArrayList<>(cardList.stream()
                .filter(card -> !card.getCardId().name().contains("FINAL"))
                .toList());

        List<Card> finalCards = new ArrayList<>(cardList.stream()
                .filter(card -> card.getCardId().name().contains("FINAL"))
                .toList());

        Collections.shuffle(normalCards);

        finalCards.sort(Comparator.comparing(
                card -> !card.getCardId().name().contains("SHAMANIC_RITUAL")
        ));

        normalCards.addAll(finalCards);
        cardList = normalCards;
    }

    /**
     * Draws and removes the top card from the deck.
     *
     * @return the drawn {@link Card}
     * @throws NoValidEraException if the deck is empty and no card can be drawn
     */
    public Card drawCard() throws NoValidEraException {
        if (cardList.isEmpty()) {
            throw new NoValidEraException("No valid era found");
        }
        return cardList.removeFirst();
    }

    /**
     * Returns the number of cards currently remaining in the deck.
     *
     * @return the number of remaining cards
     */
    public Integer size() {
        return cardList.size();
    }

    /**
     * Returns the current era associated with this deck.
     *
     * @return the current era
     */
    public Integer getCurrentEra() {
        return config.getEra();
    }

    /**
     * Advances the deck to the next era and rebuilds its card list.
     * <p>
     * If the current era is already 3 or greater, the era remains set to 3.
     * Otherwise, it is incremented by 1.
     * </p>
     */
    public void nextEraDeck() {
        this.config = new DeckConfig(
                config.getNumOfPlayers(),
                (config.getEra() >= 3) ? 3 : config.getEra() + 1,
                config.getDeckType()
        );
        this.cardList = deckBuilder.createDeck(config);
    }

    /**
     * Returns the deck builder used to create this deck.
     *
     * @return the deck builder
     */
    public DeckBuilder getDeckBuilder() {
        return deckBuilder;
    }

    /**
     * Returns the configuration of this deck.
     *
     * @return the deck configuration
     */
    public DeckConfig getConfig() {
        return config;
    }

    /**
     * Returns the list of cards currently contained in the deck.
     *
     * @return the card list
     */
    public List<Card> getCardList() {
        return cardList;
    }
}
