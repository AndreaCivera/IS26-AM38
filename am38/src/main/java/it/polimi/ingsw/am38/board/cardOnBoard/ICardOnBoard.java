package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.observers.event.ICardOnBoardListeningToEvent;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.observers.playerturn.ICardOnBoardListeningToPLayerTurn;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public interface ICardOnBoard extends INextRoundListener, ICardOnBoardListeningToEvent, ICardOnBoardListeningToPLayerTurn {
    void init(GameConfiguration config);      //GameConfig va ancora creata
    void setForNextRound();

    void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings);
}
