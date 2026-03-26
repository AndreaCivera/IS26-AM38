package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.IController.IController;
import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.NoActionAllowedException;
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

    public void applySetChooseAction(){
        for(Totem totem: biddingTrail.getTotemsOrder()){
            Action action = controller.getAction(totem);

            Boolean right = false;

            while(!right){
                try{
                    biddingTrail.setTotemAction(totem, action);
                    right = true;
                }
                catch(NoActionAllowedException e){
                    action = controller.getAction(totem);
                    right = false;
                }
            }
        }
    }

}
