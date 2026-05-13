package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.network.game.gamestate.GameState;
import it.polimi.ingsw.am38.network.game.gamestate.ITurnMachineToGameState;
import it.polimi.ingsw.am38.network.update.IVirtualView;

import java.util.List;

public enum TurnMachineState implements IControllerToTurnMachineState {

    INIT_GAME{
        @Override
        public void startGame(GameConfiguration gameConfiguration){
            System.out.println(">>> INIT_GAME startGame chiamato");
            System.out.println(">>> gameState = " + gameState);
            gameState.notifyStartGame(gameConfiguration);
            transitionToNextState();
        }

        @Override
        void transitionToNextState(){
            turnMachineNextStateSetter.setNextState(CHOOSE_ACTION);
        }
    },


    CHOOSE_ACTION{
        @Override
        public void setPosition(Totem totem, Integer position){
                gameState.notifySetPosition(totem, position);
                if(!gameState.validRemainingPlayer()){
                    transitionToNextState();
                }
        }

        @Override
        public void transitionToNextState(){
            turnMachineNextStateSetter.setNextState(PLAYER_TURN);
        }
    },

    PLAYER_TURN{
        @Override
        public void chooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
            gameState.notifyChooseCard(selectedCharacters,selectedBuildings,totem);
            if(!gameState.validRemainingPlayer()){
                transitionToNextState();
            }
        }

        @Override
        public void transitionToNextState(){
            TurnMachineState nextState = EVENT_APPLICATION;
            nextState.transitionToNextState();
        }
    },

    EVENT_APPLICATION{
        @Override
        public void transitionToNextState(){
            applyEvent();
            TurnMachineState nextState = NEXT_ROUND;
            nextState.transitionToNextState();
        }

        private void applyEvent(){
            gameState.notifyEventApplication();
        }
    },

    NEXT_ROUND{
        @Override
        public void transitionToNextState(){
            gameState.notifyEndRound();
            TurnMachineState nextState;

            if(gameState.getCurrentRound().equals(10)){
                nextState = END_GAME;
                nextState.transitionToNextState();
            }
            else {
                nextState = CHOOSE_ACTION;
            }
        }
    },

    END_GAME{
        @Override
        public void transitionToNextState(){
            TurnMachineState nextState = IDLE;
            gameState.notifyEndGame();
            nextState.transitionToNextState();
        }
    },

    IDLE{
        @Override
        public void transitionToNextState(){
            turnMachineNextStateSetter.setNextState(IDLE);
        }
    };

    private static ITurnMachineToGameState gameState;
    private static IVirtualView gameView;

    public void setTurnMachineNextStateSetter(ITurnMachineNextStateSetter turnMachineNextStateSetter) {
        TurnMachineState.turnMachineNextStateSetter = turnMachineNextStateSetter;
    }

    private static ITurnMachineNextStateSetter turnMachineNextStateSetter;

    public void setGameGameVirtualView(GameState gameState, IVirtualView gameView) {
        this.gameView = gameView;
        this.gameState = gameState;
    }

    abstract void transitionToNextState();
}
