package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.util.List;

public interface IConnection {
    void updateStartGame(GameStateDTO gameStateDTO);
    void updateSetPosition(TotemDTO totemDTO, Integer position);
    void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber);
    void updateEndGame(ScoringResultsDTO scoringResultsDTO);
    void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints);

    void updatePong();
    void updateAcceptedConnection(Totem totem);
    void updateAddNewPlayer(TotemDTO totemDTO);
    void updatePlayerState(TotemDTO totemDTO, PlayerState playerState);
    void updateEventApplied(List<EventEffect> eventEffects, CardDTO eventCardDTO);

    void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns);

    void updateScoringDatabase(List<GameResultEntry> leaderBoard);
    void updateError(GameException error);
    void updateError(ConnectionException error);
    void updatePlayerWaitingForReconnecting();

    void updatePlayerReconnected(TotemDTO totemDTO);
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase currentGamePhase);
    void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem);

    Boolean isClosed();
    void close();
}
