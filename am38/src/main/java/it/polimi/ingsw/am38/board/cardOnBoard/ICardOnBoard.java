package it.polimi.ingsw.am38.board.cardOnBoard;

import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public interface ICardOnBoard extends IInitListener, INextRoundListener {

    @Override
    void setForNextRound();

    @Override
    void init(GameConfiguration gameConfiguration);
}
