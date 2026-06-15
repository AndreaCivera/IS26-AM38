package it.polimi.ingsw.am38.model.gamestate;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;

import java.util.List;

/**
 * Defines the communication interface from the turn machine to the game state.
 * <p>
 * Implementations of this interface receive notifications about turn-machine
 * events, such as game start, position selection, card selection, event
 * application, round ending, game ending, disconnections and reconnections.
 */
public interface ITurnMachineToGameState {
    /**
     * Notifies the game state that the game has started.
     *
     * @param gameConfiguration the configuration used to start the game
     */
    void notifyStartGame(GameConfiguration gameConfiguration);

    /**
     * Notifies the game state that a player has chosen a position.
     *
     * @param totem the totem of the player choosing the position
     * @param position the selected position
     */
    void notifySetPosition(Totem totem, Integer position); // throws NoCurrentPlayerActionException, NoValidPositionException

    /**
     * Checks whether there are still active players remaining.
     *
     * @return {@code true} if there is at least one remaining valid player,
     *         {@code false} otherwise
     */
    Boolean validRemainingPlayer();

    /**
     * Notifies the game state that a player has chosen cards.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param totem the totem of the player choosing the cards
     */
    void notifyChooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem); // throws NoValidDrawnCardException, NoCurrentPlayerActionException;

    /**
     * Notifies the game state that event effects must be applied.
     */
    void notifyEventApplication();

    /**
     * Returns the current round number.
     *
     * @return the current round
     */
    Integer getCurrentRound();

    /**
     * Notifies the game state that the game has ended.
     */
    void notifyEndGame();

    /**
     * Notifies the game state that the current round has ended.
     */
    void notifyEndRound();

    /**
     * Notifies the game state that a player has disconnected.
     *
     * @param totem the totem of the disconnected player
     * @param gamePhase the game phase during which the disconnection happened
     */
    void notifyDisconnectedPlayer(Totem totem,  GamePhase gamePhase);

    /**
     * Notifies the game state that a player has reconnected.
     *
     * @param totem the totem of the reconnected player
     */
    void notifyReconnection(Totem totem);

    void notifyNewOrder();
}