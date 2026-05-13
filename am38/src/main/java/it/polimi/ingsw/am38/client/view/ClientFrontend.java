package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;
import java.util.Map;

public interface ClientFrontend {

    void onStartGame(VirtualGameState virtualGameState);

    void onSetPosition(VirtualGameState virtualGameState, VirtualTotem totem, Integer position);

    void onRoundEnded(VirtualGameState virtualGameState, Integer roundNumber);

    void onEndGame(VirtualGameState virtualGameState, Integer roundNumber, ScoringResultsDTO scoringResultsDTO);

    void onChooseCard(VirtualGameState virtualGameState, VirtualTotem totem, List<CardId> cards);

    void onGameException(GameException gameException);

    void onNewPlayerConnected(VirtualTotem totem);

    void onAcceptedConnection(Totem totem);

    void onNewPlayerState(PlayerState playerState, VirtualTotem virtualTotem);

    void onSocketConnectionError();

    void onConnectionError(ConnectionErrorType connectionErrorType);

    void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerStateMap);

    void onConnectionToLobby(List<GameParameters> gameParametersList);
}
