package it.polimi.ingsw.am38.board.deck;

import it.polimi.ingsw.am38.card.Card;

import java.util.List;

@FunctionalInterface
public interface DeckCreateMethod {
    public List<Card> create();
}
