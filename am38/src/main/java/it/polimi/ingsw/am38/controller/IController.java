package it.polimi.ingsw.am38.controller;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.playerHand.Totem;

public interface IController {
    Action getAction(Totem totem);
}
