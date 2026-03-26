package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.observers.IObserverTurnMachine;
import it.polimi.ingsw.am38.observers.Observer;

public class TurnMachine extends Thread{
    private IObserverTurnMachine observerTurnMachine;
    private TurnMachineBehaviour state;

    public TurnMachine(GameConfiguration configuration) {
        this.state = TurnMachineState.IDLE;

        this.observerTurnMachine = new Observer(configuration);
    }

    public void start(){
        state = TurnMachineState.INIT_GAME;
        while(!state.equals(TurnMachineState.IDLE)){
            state.play(observerTurnMachine);
            state = state.next(observerTurnMachine);
        }
    }
}
