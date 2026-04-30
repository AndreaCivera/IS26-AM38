package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public interface IConnection {
    void updateStartGame(GameStateDTO gameStateDTO);
    void updateSetPosition(TotemDTO totemDTO, Integer position);
    void updateRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber);
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList);

    void updateAcceptedConnection(Totem totem);
    void updateAddNewPlayer(TotemDTO totemDTO);
    void updatePlayerState(TotemDTO totemDTO, PlayerState playerState);

    void updateError(GameException error);

    Boolean isClosed();
    void close();
}
