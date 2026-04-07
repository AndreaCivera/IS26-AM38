package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;

import java.util.List;

public interface ICardOnBoardListeningToPLayerTurn {
    void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings);
}
