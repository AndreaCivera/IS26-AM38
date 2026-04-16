package it.polimi.ingsw.am38.virtualserver.messages.clientactions;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public class AddPlayerMessage implements IClientMessage {
    private Totem totem;
    private IControllerToTurnMachine controller;

    @Override
    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }
}
