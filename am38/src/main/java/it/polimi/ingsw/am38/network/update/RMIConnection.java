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
    private volatile long lastSuccesfulCall = System.currentTimeMillis();

    public RMIConnection(ClientCallback callback) {
        this.callback = callback;
    }

    public long getLastSuccesfulCall() {
        return lastSuccesfulCall;
    }

    private void safeCall(Runnable remoteCall){
        try{
            remoteCall.run();
            lastSuccesfulCall = System.currentTimeMillis();
        }catch (Exception e){
            throw new RuntimeException("Client not connected", e);
        }
    }
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        safeCall(() -> callback.onStartGame(gameStateDTO));
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        safeCall(() -> callback.onSetPosition(totemDTO, position));
    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO,  Integer roundNumber) {
        safeCall(() -> callback.onRoundEnded(gameStateDTO));
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        safeCall(() -> callback.onEndGame(scoringResultsDTO));
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        safeCall(() -> callback.onChooseCard(totemDTO, cardDTOList));
    }

    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        safeCall(() -> callback.onAddNewPlayer(totemDTO));
    }

    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        safeCall(() -> callback.onNewStatePlayer(totemDTO, playerState));
    }

    @Override
    public void updateError(GameException error) {
        safeCall(() -> callback.onError(error));
    }

    @Override
    public void close() {
        safeCall(() -> callback.close());
    }
}
