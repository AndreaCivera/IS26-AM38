package it.polimi.ingsw.am38.model.board.deck;

import it.polimi.ingsw.am38.exceptions.NoValidEraException;
import it.polimi.ingsw.am38.model.card.Card;

import java.util.Collections;
import java.util.List;

public class Deck {
    private List<Card> cardList;
    private DeckConfig config;

    private DeckBuilder deckBuilder;
    
    public Deck(Integer era, Integer numOfPlayer, DeckType deckType) {
        config = new DeckConfig(numOfPlayer, era, deckType);
        deckBuilder = new DeckBuilder();

        cardList = deckBuilder.createDeck(config);
    }

    public void shuffle(){
        Collections.shuffle(cardList);
    }

    public Card drawCard() throws NoValidEraException {
        if (cardList.isEmpty()){
            throw new NoValidEraException("No valid era found");
        }
        return cardList.removeFirst();
    }

    public Integer size(){
        return cardList.size();
    }

    public Integer getCurrentEra() {

        return config.getEra();

    }

    public void nextEraDeck(){
        this.config = new DeckConfig(config.getNumOfPlayers(), (config.getEra() >= 3) ? 3 : config.getEra() + 1, config.getDeckType());
        this.cardList = deckBuilder.createDeck(config);
    }

    public DeckBuilder getDeckBuilder() {
        return deckBuilder;
    }

    public DeckConfig getConfig() {
        return config;
    }

    public List<Card> getCardList() {
        return cardList;
    }
}
