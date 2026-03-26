package it.polimi.ingsw.am38.observers.chooseaction;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.NoActionAllowedException;

import java.util.List;

public interface IChooseActionListener {
    List<Totem> getTotemsOrder();
    void setTotemAction(Totem totem, Action action) throws NoActionAllowedException;
}
