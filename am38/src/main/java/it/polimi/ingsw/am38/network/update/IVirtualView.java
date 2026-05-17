package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.card.events.EventType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

public interface IVirtualView {
    void updateStartGame(GameStateDTO gameStateDTO);
    void updateSetPosition(TotemDTO totemDTO, Integer position);
    void updateRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber);
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints);
    void updateGameException(GameException gameException);
    void updatePlayerDisconnected(TotemDTO totemDTO);
    void updatePlayerReconnected(TotemDTO totemDTO);
    void updateEventApllied(List<EventEffect> eventEffects, CardDTO event);
}
