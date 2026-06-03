package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

public interface UIUpdater {
    void onStartGame(VirtualGameState gameState);

    void onReconnectionWaiting();

    void onConnectionServerFailed();

    void onConnectionException(ConnectionErrorType connectionException);

    void onAcceptedInGame(Totem totem);

    void onSetPosition(VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    void onEndGame(ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer deltaFoodPoint, Integer deltaPrestigePoint);

    void onGameException(GameException gameException);

    void onConnectionToLobby(Map<VirtualTotem, PlayerState> totems);

    void onNewPlayerConnected(VirtualTotem totem);

    void onReadyToPlay(VirtualTotem totem);

    void onPlayerDisconnected(VirtualTotem totem);

    void onPlayerReconnected(VirtualTotem totem);

    void onShowLobby(List<GameParameters> gameParametersList);

    void onEventApplied(List<EventEffect> eventEffects, CardId cardId);

    void onDatabaseScoring(List<GameResultEntry> scoringResults);

    void onResetAfterDisconnection();

    void onBackToMenu();
}
