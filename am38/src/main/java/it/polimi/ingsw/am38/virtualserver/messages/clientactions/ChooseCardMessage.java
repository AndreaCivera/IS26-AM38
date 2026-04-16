package it.polimi.ingsw.am38.virtualserver.messages.clientactions;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public class ChooseCardMessage implements IClientMessage{
    private Totem totem;
    private Integer cardNumber;

    @Override
    public void execute(IControllerToTurnMachine controller) {

    }
}
