package it.polimi.ingsw.am38.board.biddingTrail;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.observers.playerturn.IBiddingTrailListeningToPlayerTurn;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public interface IBiddingTrail extends INextRoundListener, IBiddingTrailListeningToPlayerTurn {
    @Override
    void setForNextRound();

    void init(GameConfiguration gameConfiguration);

    void placeTotem(Totem totem, int position);

    @Override
    List<Totem> getTotemsOrder();

    @Override
    Action getAction(Totem totem);

    void playerDisconnected(Totem totem);
}
