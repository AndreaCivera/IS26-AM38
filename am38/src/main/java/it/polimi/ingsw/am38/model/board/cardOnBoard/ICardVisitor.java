package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.events.Event;
import it.polimi.ingsw.am38.model.card.characters.Characters;

public interface ICardVisitor {
    void addCard(Characters characters);
    void addCard(Event event);
    void addCard(Building building);
}
