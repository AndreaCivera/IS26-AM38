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

    public VitualGameState() {
    }


    @Override
    public void onStartGame(VirtualGameState virtualGameState) {

    }

    Integer numOfSetPosition = 1;
    Integer totalPLayer = 2;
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
        for(GameParameters gameParameter: gameParameters) {
            System.out.println("Game parameters: " + gameParameter.getGameName() + gameParameter.getNumberOfPlayers());
        }
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
    }
}
