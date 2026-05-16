package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;
import java.util.Map;

public interface ClientFrontend {

    void onStartGame(VirtualGameState gameState);

    void onSetPosition(VirtualGameState gameState, VirtualTotem totem, Integer position, boolean placementHasEnded);

    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    void onEndGame(VirtualGameState gameState, Integer roundNumber, ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualGameState gameState, VirtualTotem totem, List<CardId> cards);

    void onEventApplied(VirtualGameState gameState, List<EventEffect> events, CardId cardId);

    void onGameException(GameException gameException);

    void onConnectionToLobby(List<GameParameters> gameParameters);

    void onNewPlayerConnected(VirtualTotem totem);

    void onAcceptedConnection(Totem totem);

    void onNewPlayerState(PlayerState playerState, VirtualTotem totem);

    void onSocketConnectionError();

    void onConnectionError(ConnectionErrorType errorType);

    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby);
}
