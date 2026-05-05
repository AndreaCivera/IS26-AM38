package it.polimi.ingsw.am38.network.game.gamevent;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.controller.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.game.gamevent.event.GameEvent;
import it.polimi.ingsw.am38.network.game.gamevent.event.PlayerDisconnected;
import it.polimi.ingsw.am38.network.game.gamevent.event.SetPosition;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.IGameEventReceiver;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.turnmachine.TurnMachine;
import it.polimi.ingsw.am38.utilities.CardCatalog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        //TODO farlo meglio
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
    public void startGame(GameConfiguration gameConfiguration) {
        controller.startGame(gameConfiguration);
    }

}
