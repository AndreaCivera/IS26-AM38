package it.polimi.ingsw.am38.model.API;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.util.List;

/**
 * Defines the operations exposed by the controller to interact with the turn machine.
 * <p>
 * This interface provides methods to start the game, set player positions,
 * submit card choices, and notify player connection status changes.
 * </p>
 */
public interface IControllerToTurnMachine {

    /**
     * Starts a new game using the specified configuration.
     *
     * @param gameConfiguration the configuration used to initialize the game
     */
    void startGame(GameConfiguration gameConfiguration);

    /**
     * Sets the position of the specified player.
     *
     * @param totem the totem identifying the player
     * @param position the position assigned to the player
     */
    void setPosition(Totem totem, Integer position);

    /**
     * Submits the cards selected by the specified player.
     *
     * @param selectedCard the list of selected character cards
     * @param selectedBuilding the list of selected building cards
     * @param totem the totem identifying the player making the choice
     */
    void chooseCard(List<Characters> selectedCard, List<Building> selectedBuilding, Totem totem);

    /**
     * Notifies the turn machine that the specified player has disconnected.
     *
     * @param totem the totem identifying the disconnected player
     */
    void playerDisconnected(Totem totem);

    /**
     * Notifies the turn machine that the specified player has reconnected.
     *
     * @param totem the totem identifying the reconnected player
     */
    void playerReconnected(Totem totem);
}