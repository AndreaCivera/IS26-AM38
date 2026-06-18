package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.List;

/**
 * Defines the behavior of a turn machine state when receiving commands from the controller.
 * <p>
 * Each state can override only the operations it supports. Unsupported operations
 * use the default implementations, which throw exceptions indicating that the
 * command is not valid in the current state.
 * </p>
 */
public interface IControllerToTurnMachineState {

    /**
     * Starts the game from this turn machine state.
     *
     * @param ctx the context used to change state and access turn-machine data
     * @param gameConfiguration the configuration used to start the game
     * @throws NoValidGameStartCallException if the game cannot be started from this state
     */
    default void startGame(ITurnMachineNextStateSetter ctx, GameConfiguration gameConfiguration) throws NoValidGameStartCallException {
        throw new NoValidGameStartCallException("Game Started error");
    }

    /**
     * Sets the position chosen by a player.
     *
     * @param ctx the context used to change state and access turn-machine data
     * @param totem the totem of the player choosing the position
     * @param position the selected position
     * @throws GameException if setting a position is not valid in this state
     */
    default void setPosition(ITurnMachineNextStateSetter ctx, Totem totem, Integer position) throws GameException {
        throw new GameException("Invalid state for setPosition", ErrorType.NO_ACTION_ALLOWED, totem);
    }

    /**
     * Handles the cards chosen by a player.
     *
     * @param ctx the context used to change state and access turn-machine data
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param totem the totem of the player choosing the cards
     * @throws GameException if choosing cards is not valid in this state
     */
    default void chooseCard(ITurnMachineNextStateSetter ctx,
                            List<Characters> selectedCharacters,
                            List<Building> selectedBuildings,
                            Totem totem) throws GameException {
        throw new GameException("Invalid state for chooseCard",  ErrorType.NO_ACTION_ALLOWED, totem);
    }

    /**
     * Handles the reconnection of a player.
     * <p>
     * By default, the reconnected player's totem is added to the pending totem
     * list if the context is available and the totem is not already present.
     * </p>
     *
     * @param ctx the context used to access pending totems
     * @param totem the totem of the reconnected player
     */
    default void playerReconnected(ITurnMachineNextStateSetter ctx, Totem totem) {
        if (ctx == null) return;

        List<Totem> pending = ctx.getPendingTotems();

        if (!pending.contains(totem)) {
            pending.add(totem);
        }
    }


    /**
     * Moves the turn machine to the next state.
     *
     * @param ctx the context used to update the current state
     */
    void transitionToNextState(ITurnMachineNextStateSetter ctx);

    /**
     * Indicates whether this state performs its transition automatically.
     *
     * @return {@code true} if the state is automatic, {@code false} otherwise
     */
    boolean isAutomatic();
}