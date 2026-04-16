package it.polimi.ingsw.am38.virtualserver.messages.clientactions;

import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

public class StartGameMessage implements IClientMessage{
    private GameConfiguration gameConfiguration;

    @Override
    public void execute(IControllerToTurnMachine controller) {
        // TODO
    }
}
