package it.polimi.ingsw.am38.client.network.connection;

import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.List;

public interface IServerToClientHandler {
    void onStartGame(GameStateDTO gameStateDTO);
    void onSetPosition(TotemDTO totemDTO, Integer position);
    void onRoundEnded(GameStateDTO gameStateDTO);
    void onEndGame(ScoringResultsDTO scoringResultsDTO);
    void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList);
    void onAddNewPlayer(TotemDTO totemDTO);
    void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState);

    void close();

    void onError(Exception error);
}
