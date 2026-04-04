package it.polimi.ingsw.am38.turnmachine;

public interface ITurnMachineNextStateSetter {
    void setNextState(TurnMachineState nextState, String updateMessage);
}
