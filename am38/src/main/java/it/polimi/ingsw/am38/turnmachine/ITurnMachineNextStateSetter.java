package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.game.gamestate.ITurnMachineToGameState;

public interface ITurnMachineNextStateSetter {
    void setState(TurnMachineState nextState);
    ITurnMachineToGameState getGameState();
}
