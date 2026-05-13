package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.StartGameVirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.errortype.ErrorType;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;

import java.util.List;
import java.util.Map;

public interface IView {
    void onStartGame(StartGameVirtualGameState gameState);

    void onSetPosition(VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameState gameState, Integer roundNumber);

    void onEndGame(ScoringResultsDTO scoringResults);

    void onChooseCard(VirtualTotem totem, List<CardId> cards);

    void onGameException(GameException gameException);

    void onConnectionToLobby(List<GameParameters> gameParameters);

    void onNewPlayerConnected(VirtualTotem totem);

    void onAcceptedConnection(Totem totem);

    void onNewPlayerState(PlayerState playerState, VirtualTotem totem);

    void onSocketConnectionError();

    void onConnectionError(ConnectionErrorType errorType);

    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby);

}
