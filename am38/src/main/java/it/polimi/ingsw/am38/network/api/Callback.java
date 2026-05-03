package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.rmi.Remote;
import java.util.List;

public interface Callback extends Remote {
    void onStartGame(GameStateDTO gameStateDTO);
    void onSetPosition(TotemDTO totemDTO, Integer position);
    void onRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber);
    void onEndGame(ScoringResultsDTO scoringResultsDTO);
    void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList);
    void onAddNewPlayer(TotemDTO totemDTO);
    void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState);

    void connectionAccepted(Totem totem);
    void updateAcceptedConnection(Totem totem);
    void close();

    void onError(GameException error);
}
