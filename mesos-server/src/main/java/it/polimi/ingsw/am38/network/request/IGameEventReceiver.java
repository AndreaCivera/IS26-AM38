package it.polimi.ingsw.am38.network.request;

import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.network.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerReconnected;
import it.polimi.ingsw.am38.network.gamevent.event.SetPosition;

/**
 * Defines the component responsible for receiving and dispatching game events.
 * <p>
 * Implementations handle player actions, game start requests, disconnection
 * events, and reconnection events.
 * </p>
 */
public interface IGameEventReceiver {

    /**
     * Handles a card-choice event.
     *
     * @param chooseCard the card-choice event to handle
     */
    void handle(ChooseCard chooseCard);

    /**
     * Handles a position-selection event.
     *
     * @param setPosition the position-selection event to handle
     */
    void handle(SetPosition setPosition);

    /**
     * Starts the game using the given configuration.
     *
     * @param gameConfiguration the game configuration used to start the game
     */
    void startGame(GameConfiguration gameConfiguration);

    /**
     * Handles a player-disconnection event.
     *
     * @param playerDisconnected the player-disconnection event to handle
     */
    void handle(PlayerDisconnected playerDisconnected);

    /**
     * Handles a player-reconnection event.
     *
     * @param playerReconnected the player-reconnection event to handle
     */
    void handle(PlayerReconnected playerReconnected);
}