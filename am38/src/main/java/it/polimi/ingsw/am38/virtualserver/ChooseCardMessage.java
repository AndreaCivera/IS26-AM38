package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public class ChooseCardMessage implements IClientMessage{
    private Totem totem;
    private Integer cardNumber;
    private IControllerToTurnMachine controller;

    @Override
    public void execute(IControllerToTurnMachine controller) {

    }
}
