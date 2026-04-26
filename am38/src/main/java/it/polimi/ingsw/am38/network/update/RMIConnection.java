package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public class RMIConnection implements IConnection {

    private final ClientCallback callback;

    public RMIConnection(ClientCallback callback) {
        this.callback = callback;
    }

    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        callback.onStartGame(gameStateDTO);
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        callback.onSetPosition(totemDTO, position);
    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO,  Integer roundNumber) {
        callback.onRoundEnded(gameStateDTO);
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        callback.onEndGame(scoringResultsDTO);
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        callback.onChooseCard(totemDTO, cardDTOList);
    }

    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        callback.onAddNewPlayer(totemDTO);
    }

    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        callback.onNewStatePlayer(totemDTO, playerState);
    }

    @Override
    public void updateError(GameException error) {
        callback.onError(error);
    }

    @Override
    public void close() {
        callback.close();
    }
}
