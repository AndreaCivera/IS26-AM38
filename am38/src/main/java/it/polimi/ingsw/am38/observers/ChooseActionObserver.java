package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.IController.IController;
import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.observers.chooseaction.IChooseActionListener;

public class ChooseActionObserver {
    IChooseActionListener biddingTrail;
    IController controller;

    public void setChooseActionListener(BiddingTrail biddingTrail){
        this.biddingTrail = biddingTrail;
    }

    public void setController(IController controller){
        this.controller = controller;
    }

    public Action getActionFromPlayer(){

    }

}
