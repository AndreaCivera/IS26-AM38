package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.exceptions.NoValidStateException;
import it.polimi.ingsw.am38.observers.IObserverTurnMachine;

public enum TurnMachineState implements ITurnMachineBehaviour {
    INIT_GAME{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyInitGame();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) {
            return CHOOSE_ACTION;
        }
    },


    CHOOSE_ACTION{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyChoseAction();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) {
            return PLAYER_TURN;
        }
    },

    PLAYER_TURN{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyPlayerTurn();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) {
            return EVENT_APPLICATION;
        }
    },

    EVENT_APPLICATION{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyEventApplication();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) {
            return NEXT_ROUND;
        }
    },

    NEXT_ROUND{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyNextRound();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) {
            if(observerTurnMachine.getCurrentRound().equals(10)){
                return END_GAME;
            } else if (observerTurnMachine.getCurrentRound() < 10) {
                return INIT_GAME;
            }
            else throw new NoValidStateException("Stato Puzzone non trovato");
        }

    },

    END_GAME{
        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            observerTurnMachine.notifyEndGame();
        }

        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) throws NoValidStateException {
            return IDLE;
        }
    },

    IDLE{
        @Override
        public TurnMachineState next(IObserverTurnMachine observerTurnMachine) throws NoValidStateException {
            return IDLE;
        }

        @Override
        public void play(IObserverTurnMachine observerTurnMachine) {
            return;
        }
    },
}
