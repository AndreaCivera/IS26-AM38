package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnection implements IConnection {

    private final ClientCallback callback;

    public RMIConnection(ClientCallback callback) {
        this.callback = callback;
    }

    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        callback.updateStartGame(gameStateDTO);
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        callback.updateSetPosition(totemDTO, position);
    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO) {
        callback.updateRoundEnded(gameStateDTO);
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        callback.updateEndGame(scoringResultsDTO);
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        callback.updateChooseCard(totemDTO, cardDTOList);
    }

    @Override
    public void close() {
        // opzionale: rimozione dal registry
    }
}
