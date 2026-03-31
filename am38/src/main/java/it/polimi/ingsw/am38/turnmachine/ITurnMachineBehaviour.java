package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.exceptions.NoValidStateException;
import it.polimi.ingsw.am38.observers.IObserverTurnMachine;

public interface ITurnMachineBehaviour {
    public void play(IObserverTurnMachine observerTurnMachine);

    public TurnMachineState next(IObserverTurnMachine observerTurnMachine) throws NoValidStateException;
}

