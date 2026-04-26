package it.polimi.ingsw.am38.network.client;

import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class TestClientCallback extends UnicastRemoteObject implements ClientCallback {

    public TestClientCallback() throws RemoteException {}

    @Override
    public void onStartGame(GameStateDTO gameStateDTO) {

    }

    @Override
    public void onSetPosition(TotemDTO totemDTO, Integer position) {

    }

    @Override
    public void onRoundEnded(GameStateDTO gameStateDTO) {

    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResultsDTO) {

    }

    @Override
    public void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {

    }

    @Override
    public void onAddNewPlayer(TotemDTO totemDTO) {

    }

    @Override
    public void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState) {

    }

    @Override
    public void close() {

    }

    @Override
    public void onError(Exception error) {

    }
}