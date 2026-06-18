package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;

import java.util.List;

/**
 * Represents the possible states of the turn machine.
 * <p>
 * Each enum constant defines the behavior allowed in that specific phase of
 * the game flow and controls the transition to the next state.
 * </p>
 */
public enum TurnMachineState implements IControllerToTurnMachineState {

    /**
     * Initial game state.
     * <p>
     * This state starts the game by notifying the game state and then moves to
     * the action choice phase.
     * </p>
     */
    INIT_GAME {
        /**
         * Starts the game using the given configuration.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         * @param gameConfiguration the configuration used to start the game
         */
        @Override
        public void startGame(ITurnMachineNextStateSetter ctx, GameConfiguration gameConfiguration) {
            ctx.getGameState().notifyStartGame(gameConfiguration);
            transitionToNextState(ctx);
        }

        /**
         * Moves the turn machine to the position choice phase.
         *
         * @param ctx the context used to update the current state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(TurnMachineState.CHOOSE_ACTION);
        }

        /**
         * Indicates that this state is not automatic.
         *
         * @return {@code false}
         */
        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    /**
     * State in which players choose their bidding trail position.
     */
    CHOOSE_ACTION {
        /**
         * Handles the position chosen by a player.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         * @param totem the totem of the player choosing the position
         * @param position the selected bidding trail position
         */
        @Override
        public void setPosition(ITurnMachineNextStateSetter ctx, Totem totem, Integer position) {
            ctx.getGameState().notifySetPosition(totem, position);

            if (!ctx.getGameState().validRemainingPlayer()) {
                ctx.getGameState().notifyNewOrder();
                transitionToNextState(ctx);
            }
        }

        /**
         * Moves the turn machine to the player card-choice phase.
         *
         * @param ctx the context used to update the current state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(PLAYER_TURN);
        }

        /**
         * Indicates that this state is not automatic.
         *
         * @return {@code false}
         */
        @Override
        public boolean isAutomatic() {
            return false;
        }
    },

    /**
     * State in which players choose cards from the board.
     */
    PLAYER_TURN {
        /**
         * Handles the cards chosen by a player.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         * @param selectedCharacters the selected character cards
         * @param selectedBuildings the selected building cards
         * @param totem the totem of the player choosing the cards
         */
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

        /**
         * Moves the turn machine to the event application phase.
         *
         * @param ctx the context used to update the current state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(EVENT_APPLICATION);
        }

        /**
         * Indicates that this state is not automatic.
         *
         * @return {@code false}
         */
        @Override
        public boolean isAutomatic(){
            return false;
        }
    },

    /**
     * Automatic state that applies event effects.
     */
    EVENT_APPLICATION {
        /**
         * Applies event effects and moves the turn machine to the next-round phase.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.getGameState().notifyEventApplication();
            ctx.setState(NEXT_ROUND);
        }

        /**
         * Indicates that this state is automatic.
         *
         * @return {@code true}
         */
        @Override
        public boolean isAutomatic(){
            return true;
        }
    },

    /**
     * Automatic state that ends the current round and prepares the next one.
     */
    NEXT_ROUND {
        /**
         * Handles pending reconnections, notifies the end of the round and moves
         * either to the next action choice phase or to the end-game phase.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            if(!ctx.getPendingTotems().isEmpty()){
                for(Totem totem : ctx.getPendingTotems()){
                    ctx.getGameState().notifyReconnection(totem);
                }
            }

            ctx.getPendingTotems().clear();

            ctx.getGameState().notifyEndRound();

            if (ctx.getGameState().getCurrentRound() == 10) {
                ctx.setState(END_GAME);
            } else {
                ctx.setState(CHOOSE_ACTION);
            }
        }

        /**
         * Indicates that this state is automatic.
         *
         * @return {@code true}
         */
        @Override
        public boolean isAutomatic(){
            return true;
        }
    },



    /**
     * Automatic state that ends the game.
     */
    END_GAME {
        /**
         * Notifies the game end and moves the turn machine back to idle.
         *
         * @param ctx the context used to access the game state and update the turn machine state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.getGameState().notifyEndGame();
            ctx.setState(IDLE);
        }

        /**
         * Indicates that this state is automatic.
         *
         * @return {@code true}
         */
        @Override
        public boolean isAutomatic(){
            return true;
        }
    },

    /**
     * Idle state of the turn machine.
     */
    IDLE {
        /**
         * Keeps the turn machine in the idle state.
         *
         * @param ctx the context used to update the current state
         */
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            ctx.setState(IDLE);
        }

        /**
         * Indicates that this state is not automatic.
         *
         * @return {@code false}
         */
        @Override
        public boolean isAutomatic(){
            return false;
        }
    };
}