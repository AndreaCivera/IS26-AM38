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

public class GuiFrontend implements  ClientFrontend{
    @Override
    public void onStartGame(VirtualGameState virtualGameState) {

    }

    @Override
    public void onSetPosition(VirtualGameState virtualGameState, VirtualTotem totem, Integer position) {

    }

    @Override
    public void onRoundEnded(VirtualGameState virtualGameState, Integer roundNumber) {

    }

    @Override
    public void onEndGame(VirtualGameState virtualGameState, Integer roundNumber, ScoringResultsDTO scoringResultsDTO) {

    }

    @Override
    public void onChooseCard(VirtualGameState virtualGameState, VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

    }

    @Override
    public void onAcceptedConnection(Totem totem) {

    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem virtualTotem) {

    }

    @Override
    public void onSocketConnectionError() {

    }

    @Override
    public void onConnectionError(ConnectionErrorType connectionErrorType) {

    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerStateMap) {

    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParametersList) {

    }
}
