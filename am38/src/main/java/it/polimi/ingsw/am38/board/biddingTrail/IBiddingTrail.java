package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.observers.chooseaction.IChooseActionListener;
import it.polimi.ingsw.am38.observers.initgame.IInitListener;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.observers.ondraw.IBiddingTrailListeningToPlayerTurn;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public interface IBiddingTrail extends IInitListener, INextRoundListener, IChooseActionListener, IBiddingTrailListeningToPlayerTurn {
    void setForNextRound();

    @Override
    void init(GameConfiguration gameConfiguration);

    @Override
    void setTotemsPosition(Totem totem);

    @Override
    List<Totem> getTotemsOrder();
}
