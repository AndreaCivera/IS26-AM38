package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public interface IBiddingTrailListeningToPlayerTurn {
    List<Totem> getTotemsOrder();
    Action getAction(Totem totem);
    
    int placeTotemBackToOrderPath(Totem totem);

    OrderPath getOrderPath();
}
