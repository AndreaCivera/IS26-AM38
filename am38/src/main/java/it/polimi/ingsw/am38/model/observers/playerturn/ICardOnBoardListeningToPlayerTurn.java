package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;

import java.util.List;

public interface ICardOnBoardListeningToPlayerTurn {
    void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings);
}
