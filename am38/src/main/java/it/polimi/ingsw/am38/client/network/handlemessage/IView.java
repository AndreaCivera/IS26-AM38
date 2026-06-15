package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerTurn;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameStateEndRound;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.List;
import java.util.Map;

public interface IView {
    void onStartGame(VirtualGameState gameState);

    void onSetPosition(VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameStateEndRound gameState, Integer roundNumber);

    void onEndGame(ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoints, Integer newPrestigePoints) ;

    void onEventApplied(List<EventEffect> events, CardId cardId);

    void onGameException(GameException gameException);

    void onConnectionToLobby(List<GameParameters> gameParameters);

    void onNewPlayerConnected(VirtualTotem totem);

    void onAcceptedConnection(Totem totem);

    void onNewPlayerState(PlayerState playerState, VirtualTotem totem);

    void onSocketConnectionError();

    void onRmiConnectionError();

    void onConnectionError(ConnectionErrorType errorType);

    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby);

    void onDatabaseScoring(List<GameResultEntry> leaderBoard);

    void onPlayerReconnected(VirtualTotem totem);

    void onPlayerReconnectionAccepted(Totem totem, VirtualGameState virtualGameState);

    void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase);

    void onReconnectionWaiting();

    void onResetAfterDisconnection();

    void onNewPlayerOrder(List<VirtualPlayerTurn> playerTurns);
}
