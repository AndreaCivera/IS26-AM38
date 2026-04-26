package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ClientCallback extends Remote {
    void updateStartGame(GameStateDTO gameStateDTO);
    void updateSetPosition(TotemDTO totemDTO, Integer position);
    void updateRoundEnded(GameStateDTO gameStateDTO);
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList);
    void onError(String message) throws RemoteException;
}
