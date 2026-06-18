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

/**
 * RMI callback implementation used by the client to receive server updates.
 *
 * <p>This class implements {@link Callback} and is exported as a remote object so
 * that the server can invoke client-side callback methods through RMI. Each callback
 * received from the server is converted into a corresponding {@link ServerMessage}
 * and inserted into a {@link MessageServerQueue}.</p>
 *
 * <p>The queued messages are later consumed by the client update handling layer,
 * which updates the client view and virtual model.</p>
 */
public class CallBackHandler extends UnicastRemoteObject implements Callback {
    private final MessageServerQueue queue;

    /**
     * Creates a new RMI callback handler.
     *
     * @param queue the queue used to store server messages received through callbacks
     * @throws RemoteException if the remote object cannot be exported
     */
    public CallBackHandler(MessageServerQueue queue) throws RemoteException {
        this.queue = queue;
    }

    /**
     * Receives the list of players in the selected lobby.
     *
     * @param playerInLobby the players currently present in the selected lobby
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void onSelectedLobby(List<PlayerInLobbyDTO> playerInLobby) throws RemoteException {
        PlayerInLobbyUpdate msg = new PlayerInLobbyUpdate(playerInLobby);
        queue.enqueue(msg);
    }

    /**
     * Receives the initial game state when the game starts.
     *
     * @param gameStateDTO the DTO containing the initial game state
     */
    @Override
    public void onStartGame(GameStateDTO gameStateDTO) {
        StartGameUpdate msg = new StartGameUpdate(gameStateDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives an update about a player position change.
     *
     * @param totemDTO the DTO representing the player whose position changed
     * @param position the selected position
     */
    @Override
    public void onSetPosition(TotemDTO totemDTO, Integer position) {
        SetPositionUpdate msg = new SetPositionUpdate(position, totemDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives the game state at the end of a round.
     *
     * @param gameStateDTO the DTO containing end-of-round game information
     * @param roundNumber the number of the round that has ended
     */
    @Override
    public void onRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate msg = new RoundEndedUpdate(gameStateDTO, roundNumber);
        queue.enqueue(msg);
    }

    /**
     * Receives the final scoring results when the game ends.
     *
     * @param scoringResultsDTO the DTO containing final scoring results
     */
    @Override
    public void onEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate msg = new EndGameScoringUpdate(scoringResultsDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives a choose-card update from the server.
     *
     * @param totemDTO the DTO representing the player involved in the choice
     * @param cardDTOList the list of cards available for the choice
     * @param newPrestigePoint the updated amount of prestige points
     * @param newFoodPoint the updated amount of food points
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newPrestigePoint, Integer newFoodPoint) throws RemoteException {
        ChooseCardUpdate msg = new ChooseCardUpdate(cardDTOList, totemDTO, newPrestigePoint, newFoodPoint);
        queue.enqueue(msg);
    }

    /**
     * Receives a notification that a new player has joined.
     *
     * @param totemDTO the DTO representing the newly connected player
     */
    @Override
    public void onAddNewPlayer(TotemDTO totemDTO) {
        NewPlayerConnectedUpdate msg = new NewPlayerConnectedUpdate(totemDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives an update about a player's state.
     *
     * @param totemDTO the DTO representing the player whose state changed
     * @param playerState the new player state
     */
    @Override
    public void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState) {
        NewPlayerStateUpdate msg = new NewPlayerStateUpdate(playerState, totemDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives a pong response from the server.
     */
    @Override
    public void onPong() {
        Pong pong = new Pong();
        queue.enqueue(pong);
    }

    /**
     * Receives an update describing the effects applied by an event card.
     *
     * @param eventApplied the list of effects applied to players
     * @param event the DTO representing the applied event card
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventApplied, CardDTO event) throws RemoteException {
        EventEffectUpdate eventEffectUpdate = new EventEffectUpdate(event, eventApplied);
        queue.enqueue(eventEffectUpdate);
    }

    /**
     * Receives a notification that a player has reconnected.
     *
     * @param totemDTO the DTO representing the reconnected player
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) throws RemoteException {
        PlayerReconnectedUpdate msg = new PlayerReconnectedUpdate(totemDTO);
        queue.enqueue(msg);
    }

    /**
     * Receives a notification that a player has disconnected.
     *
     * @param totemDTO the DTO representing the disconnected player
     * @param gamePhase the game phase active when the disconnection occurred
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) throws RemoteException {
        PlayerDisconnectedUpdate msg = new PlayerDisconnectedUpdate(totemDTO, gamePhase);
        queue.enqueue(msg);
    }

    /**
     * Receives the list of available game lobby configurations.
     *
     * @param gameParameters the available game lobby configurations
     */
    @Override
    public void onSendGameParameters(List<GameParameters> gameParameters) {
        queue.enqueue(new GameLobbyListUpdate(gameParameters));
    }

    /**
     * Receives confirmation that the client connection has been accepted.
     *
     * @param totem the totem assigned to the local player
     */
    @Override
    public void updateAcceptedConnection(Totem totem) {
        AcceptedConnectionUpdate msg = new AcceptedConnectionUpdate(totem);
        queue.enqueue(msg);
    }

    /**
     * Receives leaderboard results from the server.
     *
     * @param leaderBoard the leaderboard entries retrieved from the database
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void onScoringDatabase(List<GameResultEntry> leaderBoard) throws RemoteException {
        DatabaseScoringUpdate msg = new DatabaseScoringUpdate(leaderBoard);
        queue.enqueue(msg);
    }

    /**
     * Receives a game-related error from the server.
     *
     * @param error the game exception sent by the server
     */
    @Override
    public void onError(GameException error) {
        ErrorGameMessage msg = new ErrorGameMessage(error);
        queue.enqueue(msg);
    }

    /**
     * Receives a connection-related error from the server.
     *
     * @param error the connection exception sent by the server
     */
    public void onError(ConnectionException error) {
        ErrorConnectionMessage msg = new ErrorConnectionMessage(error);
        queue.enqueue(msg);
    }

    /**
     * Receives confirmation that the client has quit the current game or lobby.
     */
    @Override
    public void onQuitGame() {
        queue.enqueue(new QuitFromLobbyUpdate());
    }

    /**
     * Receives a notification that the server is waiting for reconnection activation.
     */
    @Override
    public void onReconnectionWaiting() {
        queue.enqueue(new ReconnectionWaitingUpdate());
    }

    /**
     * Receives confirmation that the player has been activated after reconnection.
     *
     * @param totem the totem of the reconnected player
     * @param gameStateDTO the current game state after reconnection
     */
    @Override
    public void onPlayerActivated(Totem totem, GameStateDTO gameStateDTO) {
        queue.enqueue(new ReconnectionAcceptedUpdate(totem, gameStateDTO));
    }

    /**
     * Receives an RMI connection error notification.
     *
     * @throws RemoteException if the remote callback invocation fails
     */
    @Override
    public void onRmiConnectionError() throws RemoteException {
        queue.enqueue(new ErrorRmiConnectionMessage(ConnectionErrorType.RECONNECTION_FAILED));
    }

    /**
     * Receives an update about the current player turn order.
     *
     * @param playerTurns the updated player turn order
     */
    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        queue.enqueue(new NewPlayerTurnUpdate(playerTurns));
    }
}