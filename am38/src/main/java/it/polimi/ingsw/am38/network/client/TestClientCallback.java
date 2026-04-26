package it.polimi.ingsw.am38.network.client;

import it.polimi.ingsw.am38.network.api.ClientCallback;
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
    public void updateStartGame(GameStateDTO gameStateDTO) {

    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {

    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO) {

    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {

    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {

    }

    @Override
    public void onError(String message) throws RemoteException {
        System.err.println("ERRORE DAL SERVER: " + message);
    }
}