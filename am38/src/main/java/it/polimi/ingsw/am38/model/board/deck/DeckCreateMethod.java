package it.polimi.ingsw.am38.model.board.deck;

import it.polimi.ingsw.am38.model.card.Card;

import java.util.List;

@FunctionalInterface
public interface DeckCreateMethod {
    public List<Card> create();
}
