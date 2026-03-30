package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.card.characters.Character;

public interface ICardVisitor {
    void addCard(Character character);
    void addCard(Event event);
    void addCard(Building building);
}
