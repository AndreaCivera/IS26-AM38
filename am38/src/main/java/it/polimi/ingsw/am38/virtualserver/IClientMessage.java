package it.polimi.ingsw.am38.virtualserver;

import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;

public interface IClientMessage {
    void execute(IControllerToTurnMachine controller);
}
