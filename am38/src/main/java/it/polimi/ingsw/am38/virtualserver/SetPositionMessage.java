package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public class SetPositionMessage implements IClientMessage {
    private BiddingTrail biddingTrail;
    private IControllerToTurnMachine controller;

    @Override
    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }
}
