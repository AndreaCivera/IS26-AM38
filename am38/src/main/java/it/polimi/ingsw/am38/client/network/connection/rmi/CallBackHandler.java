package it.polimi.ingsw.am38.client.network.connection.rmi;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.MessageServerQueue;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Map;

public class CallBackHandler extends UnicastRemoteObject implements Callback {
    private final MessageServerQueue queue;

    public CallBackHandler(MessageServerQueue queue) throws RemoteException {
        this.queue = queue;
    }


    @Override
    public void onSelectedLobby(Map<TotemDTO, PlayerState> playerInLobby) throws RemoteException {
        SelectedGameLobbyUpdate msg = new SelectedGameLobbyUpdate(playerInLobby);
        queue.enqueue(msg);
    }

    @Override
    public void onStartGame(GameStateDTO gameStateDTO) {
        StartGameUpdate msg = new StartGameUpdate(gameStateDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onSetPosition(TotemDTO totemDTO, Integer position){
        SetPositionUpdate msg = new SetPositionUpdate(position, totemDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate msg = new RoundEndedUpdate(gameStateDTO, roundNumber);
        queue.enqueue(msg);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate msg = new EndGameScoringUpdate(scoringResultsDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        ChooseCardUpdate msg = new ChooseCardUpdate(cardDTOList, totemDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onAddNewPlayer(TotemDTO totemDTO) {
        NewPlayerConnectedUpdate msg = new NewPlayerConnectedUpdate(totemDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState) {
        NewPlayerStateUpdate msg = new NewPlayerStateUpdate(playerState, totemDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onPong() {
        Pong pong = new Pong();
        queue.enqueue(pong);
    }

    @Override
    public void onSendGameParameters(List<GameParameters> gameParameters) {
        queue.enqueue(new GameLobbyListUpdate(gameParameters));
    }

    @Override
    public void updateAcceptedConnection(Totem totem) {
        AcceptedConnectionUpdate msg = new AcceptedConnectionUpdate(totem);
        queue.enqueue(msg);
    }

    @Override
    public void close() {
        // TODO
    }

    @Override
    public void onError(GameException error) {
        ErrorGameMessage msg = new ErrorGameMessage(error);
        queue.enqueue(msg);
    }

    @Override
    public void onError(ConnectionException error) throws RemoteException {
        //TODO
    }
}
