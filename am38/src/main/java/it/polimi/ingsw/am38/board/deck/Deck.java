package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.card.*;

import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Card> cardList;
    private DeckConfig config;

    private DeckBuilder deckBuilder;
    
    public Deck(Integer era, Integer numOfPlayer, DeckType deckType) {
        this.config = new DeckConfig(numOfPlayer,era, deckType);
        this.deckBuilder = new DeckBuilder();

        this.cardList = deckBuilder.createDeck(config);
    }

    public void shuffle(){
        Collections.shuffle(cardList);
    }

    public Card drawCard(){
        return cardList.removeFirst();
    }

    public Integer size(){
        return cardList.size();
    }

    public Integer getCurrentEra(){
        return config.getEra();
    }

    public void nextEraDeck(){
        this.config = new DeckConfig(config.getNumOfPlayers(), config.getEra() + 1, config.getDeckType());
        this.cardList = deckBuilder.createDeck(config);
    }
}
