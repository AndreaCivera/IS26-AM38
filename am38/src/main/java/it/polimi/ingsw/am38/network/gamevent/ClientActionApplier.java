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
 * Receives client-generated game events and applies them to the game controller.
 *
 * <p>This class implements {@link IGameEventReceiver} and translates network-level
 * events (received from clients) into calls to the {@link IControllerToTurnMachine}
 * (a {@link TurnMachine} instance). It also uses {@link SessionManager} to ensure
 * that actions are only processed for connected players.</p>
 */
public class ClientActionApplier implements IGameEventReceiver {
    private final IControllerToTurnMachine controller;

    private final SessionManager sessionManager;

    /**
     * Creates a ClientActionApplier that will forward client events to a new
     * {@link TurnMachine} built with the provided virtual view.
     *
     * @param iVirtualView   the virtual view to pass to the TurnMachine controller
     * @param sessionManager the session manager used to verify player connectivity
     */
    public ClientActionApplier(IVirtualView iVirtualView, SessionManager sessionManager) {
        this.controller = new TurnMachine(iVirtualView);
        this.sessionManager = sessionManager;
    }

    /**
     * Handles a choose-card event from a client: converts {@link CardDTO} instances
     * to model card types and forwards the choice to the controller.
     *
     * <p>The method ignores the event if the sending player is not connected according
     * to {@link SessionManager#isConnected}.</p>
     *
     * @param message the {@link ChooseCard} event received from the client
     */
    @Override
    public void handle(ChooseCard message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        List<Characters> selectedCharacters = new ArrayList<>();
        List<Building> selectedBuildings = new ArrayList<>();
        for (CardDTO character : message.getCharacterCards()){
            selectedCharacters.add((Characters) CardCatalog.get(character.Id()));
        }
        for (CardDTO building : message.getBuildingCards()){
            selectedBuildings.add((Building) CardCatalog.get(building.Id()));
        }
        controller.chooseCard(selectedCharacters, selectedBuildings, message.getTotem());
    }

    /**
     * Handles a set-position event from a client by forwarding it to the controller.
     * The event is ignored if the player is not currently connected.
     *
     * @param message the {@link SetPosition} event with position data
     */
    @Override
    public void handle(SetPosition message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        controller.setPosition(message.getTotem(), message.getPosition());
    }

    /**
     * Handles a player disconnection event by notifying the controller.
     *
     * @param event the {@link PlayerDisconnected} event for the disconnected player
     */
    public void handle(PlayerDisconnected event){
        controller.playerDisconnected(event.getTotem());
    }

    /**
     * Handles a player reconnection event by notifying the controller.
     *
     * @param playerReconnected the {@link PlayerReconnected} event containing the totem
     */
    @Override
    public void handle(PlayerReconnected playerReconnected) {
        controller.playerReconnected(playerReconnected.getTotem());
    }

    /**
     * Starts the game on the controller with the provided configuration.
     *
     * @param gameConfiguration the {@link GameConfiguration} used to initialize the game
     */
    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        controller.startGame(gameConfiguration);
    }
}