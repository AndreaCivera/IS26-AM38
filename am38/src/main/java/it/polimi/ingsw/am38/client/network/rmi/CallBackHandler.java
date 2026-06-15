package it.polimi.ingsw.am38.client.network.rmi;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class CallBackHandler extends UnicastRemoteObject implements Callback {
    private final MessageServerQueue queue;

    public CallBackHandler(MessageServerQueue queue) throws RemoteException {
        this.queue = queue;
    }

    @Override
    public void onSelectedLobby(List<PlayerInLobbyDTO> playerInLobby) throws RemoteException {
        PlayerInLobbyUpdate msg = new PlayerInLobbyUpdate(playerInLobby);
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
    public void onRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate msg = new RoundEndedUpdate(gameStateDTO, roundNumber);
        queue.enqueue(msg);
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate msg = new EndGameScoringUpdate(scoringResultsDTO);
        queue.enqueue(msg);
    }

    @Override
    public void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newPrestigePoint, Integer newFoodPoint) throws RemoteException {
        ChooseCardUpdate msg = new ChooseCardUpdate(cardDTOList, totemDTO,  newPrestigePoint, newFoodPoint);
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
    public void updateEventApplied(List<EventEffect> eventApplied, CardDTO event) throws RemoteException {
        EventEffectUpdate eventEffectUpdate = new EventEffectUpdate(event, eventApplied);
        queue.enqueue(eventEffectUpdate);
    }

    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) throws RemoteException {
        PlayerReconnectedUpdate msg = new PlayerReconnectedUpdate(totemDTO);
        queue.enqueue(msg);
    }

    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) throws RemoteException {

        PlayerDisconnectedUpdate msg = new PlayerDisconnectedUpdate(totemDTO, gamePhase);
        queue.enqueue(msg);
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
    public void onScoringDatabase(List<GameResultEntry> leaderBoard) throws RemoteException {
        DatabaseScoringUpdate msg = new DatabaseScoringUpdate(leaderBoard);
        queue.enqueue(msg);
    }

    @Override
    public void onError(GameException error) {
        ErrorGameMessage msg = new ErrorGameMessage(error);
        queue.enqueue(msg);
    }


    public void onError(ConnectionException error) {
        ErrorConnectionMessage msg = new ErrorConnectionMessage(error);
        queue.enqueue(msg);
    }

    @Override
    public void onQuitGame(){
        queue.enqueue(new QuitFromLobbyUpdate());
    }

    @Override
    public void onReconnectionWaiting(){
        queue.enqueue(new ReconnectionWaitingUpdate());
    }

    @Override
    public void onPlayerActivated(Totem totem, GameStateDTO gameStateDTO){
        queue.enqueue(new ReconnectionAcceptedUpdate(totem, gameStateDTO));
    }

    @Override
    public void onRmiConnectionError() throws RemoteException {
        queue.enqueue(new ErrorRmiConnectionMessage(ConnectionErrorType.RECONNECTION_FAILED));
    }

    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        queue.enqueue(new NewPlayerTurnUpdate(playerTurns));
    }
}
