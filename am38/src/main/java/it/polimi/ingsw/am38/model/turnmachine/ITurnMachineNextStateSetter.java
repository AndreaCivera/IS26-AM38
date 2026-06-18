package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.gamestate.ITurnMachineToGameState;

import java.util.List;

/**
 * Defines the context operations needed by turn machine states to move to the
 * next state and access shared turn-machine data.
 * <p>
 * Implementations allow a state to update the current {@link TurnMachineState},
 * access the game state, and retrieve the list of pending player totems.
 * </p>
 */
public interface ITurnMachineNextStateSetter {
    /**
     * Sets the next turn machine state.
     *
     * @param nextState the next state to set
     */
    void setState(TurnMachineState nextState);

    /**
     * Returns the game state connected to the turn machine.
     *
     * @return the game state interface used by the turn machine
     */
    ITurnMachineToGameState getGameState();

    /**
     * Returns the list of pending totems.
     *
     * @return the list of pending player totems
     */
    List<Totem> getPendingTotems();
}