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

public class ClientActionApplier implements IGameEventReceiver {
    private final IControllerToTurnMachine controller;

    private final SessionManager sessionManager;

    public ClientActionApplier(IVirtualView iVirtualView, SessionManager sessionManager) {
        this.controller = new TurnMachine(iVirtualView);
        this.sessionManager = sessionManager;
    }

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

    @Override
    public void handle(SetPosition message) {
        if (!sessionManager.isConnected(message.getTotem())) {
            return;
        }
        controller.setPosition(message.getTotem(), message.getPosition());
    }


    public void handle(PlayerDisconnected event){
        controller.playerDisconnected(event.getTotem());
    }

    @Override
    public void handle(PlayerReconnected playerReconnected) {
        controller.playerReconnected(playerReconnected.getTotem());
    }

    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        controller.startGame(gameConfiguration);
    }
}
