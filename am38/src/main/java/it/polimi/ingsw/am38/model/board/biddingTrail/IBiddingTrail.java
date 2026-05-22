package it.polimi.ingsw.am38.model.board.biddingTrail;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.observers.nextround.INextRoundListener;
import it.polimi.ingsw.am38.model.observers.playerturn.IBiddingTrailListeningToPlayerTurn;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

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
