package it.polimi.ingsw.am38.model.API;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

public interface IVirtualView {
    void updateStartGame(GameStateDTO gameStateDTO);
    void updateSetPosition(TotemDTO totemDTO, Integer position);
    void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber);
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints);
    void updateGameException(GameException gameException);
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase);
    void updatePlayerReconnected(TotemDTO totemDTO);
    void updateEventApplied(List<EventEffect> eventEffects, CardDTO event);
    void updateDatabaseScoring(List<GameResultEntry> scoringResults);
    void activateReconnectedPlayer(Totem totem);
}
