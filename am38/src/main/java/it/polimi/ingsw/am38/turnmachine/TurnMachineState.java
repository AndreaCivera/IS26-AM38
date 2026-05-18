package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;

import java.util.List;

public enum TurnMachineState implements IControllerToTurnMachineState {

    INIT_GAME {
        @Override
        public void startGame(ITurnMachineNextStateSetter ctx, GameConfiguration gameConfiguration) {
            ctx.getGameState().notifyStartGame(gameConfiguration);
            transitionToNextState(ctx);
        }

        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(TurnMachineState.CHOOSE_ACTION);
        }

        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    CHOOSE_ACTION {
        @Override
        public void setPosition(ITurnMachineNextStateSetter ctx, Totem totem, Integer position) {
            ctx.getGameState().notifySetPosition(totem, position);
            if (!ctx.getGameState().validRemainingPlayer()) {
                transitionToNextState(ctx);
            }
        }

        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(PLAYER_TURN);
        }


        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    PLAYER_TURN {
        @Override
        public void chooseCard(ITurnMachineNextStateSetter ctx,
                               List<Characters> selectedCharacters,
                               List<Building> selectedBuildings,
                               Totem totem) {

            ctx.getGameState().notifyChooseCard(selectedCharacters, selectedBuildings, totem);

            if (!ctx.getGameState().validRemainingPlayer()) {
                transitionToNextState(ctx);
            }
        }

        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(EVENT_APPLICATION);
        }

        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    EVENT_APPLICATION {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.getGameState().notifyEventApplication();
            ctx.setState(NEXT_ROUND);
        }

        @Override
        public boolean isAutomatic(){
            return true;
        }
    },

    NEXT_ROUND {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.getGameState().notifyEndRound();

            if (ctx.getGameState().getCurrentRound().equals(10)) {
                ctx.setState(END_GAME);
            } else {
                ctx.setState(CHOOSE_ACTION);
            }
        }

        @Override
        public void reconnectPlayers(List<Totem> totems, ITurnMachineNextStateSetter ctx){
            for(Totem totem : totems){
                ctx.getGameState().notifyReconnection(totem);
            }
            totems.clear();
        }

        @Override
        public boolean isAutomatic(){
            return true;
        }
    },



    END_GAME {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.getGameState().notifyEndGame();
            ctx.setState(IDLE);
        }

        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    IDLE {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(IDLE);
        }

        @Override
        public boolean isAutomatic(){
            return false;
        }
    };
}
