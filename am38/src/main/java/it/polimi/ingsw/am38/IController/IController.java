package it.polimi.ingsw.am38.IController;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.playerHand.Totem;

public interface IController {
    Action getAction(Totem totem);
}
