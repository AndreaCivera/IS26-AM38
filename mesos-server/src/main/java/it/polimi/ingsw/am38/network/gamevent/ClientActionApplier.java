package it.polimi.ingsw.am38.network.gamevent;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.API.IControllerToTurnMachine;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.gamevent.event.PlayerReconnected;
import it.polimi.ingsw.am38.network.gamevent.event.SetPosition;
import it.polimi.ingsw.am38.network.request.IGameEventReceiver;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachine;
import it.polimi.ingsw.am38.model.card.CardCatalog;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies game events received from clients to the game controller.
 *
 * <p>This class implements {@link IGameEventReceiver} and translates network-level
 * events into calls to an {@link IControllerToTurnMachine}. The controller used by
 * this class is a {@link TurnMachine} created with the provided {@link IVirtualView}.</p>
 *
 * <p>For player actions that require an active connection, the associated
 * {@link SessionManager} is used to verify whether the player can currently send
 * game commands.</p>
 */
public class ClientActionApplier implements IGameEventReceiver {
    private final IControllerToTurnMachine controller;

    private final SessionManager sessionManager;

    /**
     * Creates a new client action applier.
     *
     * <p>A new {@link TurnMachine} is created and used as the controller that receives
     * the translated client actions.</p>
     *
     * @param iVirtualView the virtual view used by the turn machine to send game updates
     * @param sessionManager the session manager used to verify player connectivity
     */
    public ClientActionApplier(IVirtualView iVirtualView, SessionManager sessionManager) {
        this.controller = new TurnMachine(iVirtualView);
        this.sessionManager = sessionManager;
    }

    /**
     * Handles a choose-card event received from a client.
     *
     * <p>If the player associated with the event is not connected, the event is ignored.
     * Otherwise, the received {@link CardDTO} objects are converted into model
     * {@link Characters} and {@link Building} instances through the {@link CardCatalog},
     * then forwarded to the controller.</p>
     *
     * @param message the choose-card event received from the client
     */
    @Override
    public void handle(ChooseCard message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        List<Characters> selectedCharacters = new ArrayList<>();
        List<Building> selectedBuildings = new ArrayList<>();
        for (CardDTO character : message.getCharacterCards()) {
            selectedCharacters.add((Characters) CardCatalog.get(character.Id()));
        }
        for (CardDTO building : message.getBuildingCards()) {
            selectedBuildings.add((Building) CardCatalog.get(building.Id()));
        }
        controller.chooseCard(selectedCharacters, selectedBuildings, message.getTotem());
    }

    /**
     * Handles a set-position event received from a client.
     *
     * <p>If the player associated with the event is not connected, the event is ignored.
     * Otherwise, the selected position is forwarded to the controller.</p>
     *
     * @param message the set-position event containing the player totem and selected position
     */
    @Override
    public void handle(SetPosition message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        controller.setPosition(message.getTotem(), message.getPosition());
    }

    /**
     * Handles a player-disconnected event by notifying the controller.
     *
     * @param event the player-disconnected event containing the disconnected player's totem
     */
    public void handle(PlayerDisconnected event) {
        controller.playerDisconnected(event.getTotem());
    }

    /**
     * Handles a player-reconnected event by notifying the controller.
     *
     * @param playerReconnected the player-reconnected event containing the reconnected player's totem
     */
    @Override
    public void handle(PlayerReconnected playerReconnected) {
        controller.playerReconnected(playerReconnected.getTotem());
    }

    /**
     * Starts the game using the specified configuration.
     *
     * @param gameConfiguration the configuration used to initialize the game
     */
    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        controller.startGame(gameConfiguration);
    }
}