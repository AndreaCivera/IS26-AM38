package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;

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
            reconnectPlayers(ctx.getPendingTotems(), ctx);

            ctx.getGameState().notifySetPosition(totem, position);

            if (!ctx.getGameState().validRemainingPlayer()) {
                transitionToNextState(ctx);
            }
        }

        private void reconnectPlayers(List<Totem> totems, ITurnMachineNextStateSetter ctx) {
            if (totems == null || totems.isEmpty()) return;

            for (Totem totem : totems) {
                ctx.getGameState().notifyReconnection(totem);
            }
            totems.clear();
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

            System.out.println(ctx.getGameState().getCurrentRound());

            if (ctx.getGameState().getCurrentRound().equals(10)) {
                ctx.setState(END_GAME);
            } else {
                ctx.setState(CHOOSE_ACTION);
            }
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
