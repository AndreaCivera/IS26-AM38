package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.List;

public interface IBiddingTrailListeningToPlayerTurn {
    List<Totem> getTotemsOrder();
    Action getAction(Totem totem);
    
    int placeTotemBackToOrderPath(Totem totem);

    OrderPath getOrderPath();
}
