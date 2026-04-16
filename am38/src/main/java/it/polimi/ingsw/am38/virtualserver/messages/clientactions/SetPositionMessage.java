package it.polimi.ingsw.am38.virtualserver.messages.clientactions;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public class SetPositionMessage implements IClientMessage {
    private BiddingTrail biddingTrail;

    @Override
    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }
}
