package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.gamestate.GameState;
import it.polimi.ingsw.am38.gamestate.ITurnMachineToGameState;

import java.util.List;

public enum TurnMachineState implements IControllerToTurnMachineState {

    INIT_GAME{
        @Override
        public void addPlayer(ColorType color, String playerName) {
            gameState.notifyAddPlayer(color,playerName);
        }

        @Override
        public void startGame(GameConfiguration gameConfiguration){
            gameState.notifyStartGame(gameConfiguration);
            transitionToNextState();
        }

        @Override
        void transitionToNextState(){
            turnMachineNextStateSetter.setNextState(CHOOSE_ACTION, "UpdatedState");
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
            turnMachineNextStateSetter.setNextState(PLAYER_TURN, "UpdatedState");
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
            turnMachineNextStateSetter.setNextState(nextState, "UpdatedState");
            nextState.transitionToNextState();
        }
    },

    EVENT_APPLICATION{
        @Override
        public void transitionToNextState(){
            applyEvent();
            TurnMachineState nextState = NEXT_ROUND;
            turnMachineNextStateSetter.setNextState(nextState,"UpdatedState");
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
                turnMachineNextStateSetter.setNextState(nextState,"UpdatedState");
                nextState.transitionToNextState();
            }
            else {
                nextState = CHOOSE_ACTION;
                turnMachineNextStateSetter.setNextState(nextState,"UpdatedState");
            }
        }
    },

    END_GAME{
        @Override
        public void transitionToNextState(){
            TurnMachineState nextState = IDLE;
            turnMachineNextStateSetter.setNextState(IDLE,gameState.getFinalResult());
            nextState.transitionToNextState();
        }
    },

    IDLE{
        @Override
        public void transitionToNextState(){
            turnMachineNextStateSetter.setNextState(IDLE,"GameEnd");
        }
    };

    private static ITurnMachineToGameState gameState;

    public void setTurnMachineNextStateSetter(ITurnMachineNextStateSetter turnMachineNextStateSetter) {
        TurnMachineState.turnMachineNextStateSetter = turnMachineNextStateSetter;
    }

    private static ITurnMachineNextStateSetter turnMachineNextStateSetter;

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    private static UpdaterMerger merger = new UpdaterMerger();
    abstract void transitionToNextState();
}
