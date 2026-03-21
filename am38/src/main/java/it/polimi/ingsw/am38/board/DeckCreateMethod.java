package it.polimi.ingsw.am38.board;

import it.polimi.ingsw.am38.card.Card;

import java.util.List;

@FunctionalInterface
public interface DeckCreateMethod {
    public List<Card> create();
}
