package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public class StartGameMessage implements IClientMessage{
    private GameConfiguration gameConfiguration;
    private IControllerToTurnMachine controller;

    @Override
    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }
}
