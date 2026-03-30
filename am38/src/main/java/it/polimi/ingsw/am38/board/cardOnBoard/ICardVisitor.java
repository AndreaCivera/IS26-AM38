package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.characters.Character;

public interface ICardVisitor {
    public void addCard(Character character);
    public void addCard(Event event);
}
