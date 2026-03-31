package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.exceptions.NoValidStateException;
import it.polimi.ingsw.am38.observers.IObserverTurnMachine;
import it.polimi.ingsw.am38.observers.Observer;

public class TurnMachine{
    private IObserverTurnMachine observerTurnMachine;
    private ITurnMachineBehaviour state;

    public TurnMachine(GameConfiguration configuration) {
        this.state = TurnMachineState.IDLE;

        this.observerTurnMachine = new Observer(configuration);
    }

    public void start(){
        state = TurnMachineState.INIT_GAME;
        while(!state.equals(TurnMachineState.IDLE)){
            state.play(observerTurnMachine);
            try{
                state = state.next(observerTurnMachine);
            }
            catch(NoValidStateException e){
                System.out.println("Invalid State Accepted");
            }
        }
    }
}
