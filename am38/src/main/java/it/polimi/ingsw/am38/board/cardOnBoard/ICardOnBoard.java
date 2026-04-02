package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.observers.event.ICardOnBoardListeningToEvent;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public interface ICardOnBoard extends IInitListener, INextRoundListener, ICardOnBoardListeningToEvent {
    void init(GameConfiguration config);      //GameConfig va ancora creata
    void setForNextRound();
}
