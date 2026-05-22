package it.polimi.ingsw.am38.model.board.cardOnBoard;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.observers.event.ICardOnBoardListeningToEvent;
import it.polimi.ingsw.am38.model.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.model.observers.playerturn.ICardOnBoardListeningToPlayerTurn;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.card.characters.Characters;

import java.util.List;

public interface ICardOnBoard extends INextRoundListener, ICardOnBoardListeningToEvent, ICardOnBoardListeningToPlayerTurn {
    void init(GameConfiguration config);      //GameConfig va ancora creata
    void setForNextRound();

    void drawSetOfCard(Action action, List<Characters> selectedCharacters, List<Building> selectedBuildings) throws NoValidActionException;
}
