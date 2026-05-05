package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.gui.lobby.controller.LobbyController;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.ArrayList;
import java.util.List;

public class VitualGameState implements IView {
    private final LobbyController lobbyController;

    public VitualGameState(LobbyController lobbyController) {
        this.lobbyController = lobbyController;
    }


    @Override
    public void onStartGame(VirtualGameState virtualGameState) {

    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        // TODO
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        System.out.println("Connection to lobby");
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        lobbyController.onNewPlayerConnected(totem);
    }
}
