package it.polimi.ingsw.am38.client.network.handlemessage;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.client.network.ping.HeartbeatManager;
import it.polimi.ingsw.am38.client.network.virtualmodel.DTOVirtualMapper;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameStateEndRound;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consumes server update messages and forwards them to the client view.
 *
 * <p>This class continuously retrieves {@link ServerMessage} instances from a
 * {@link MessageServerQueue}, dispatches them to the registered handler method and
 * notifies the {@link HeartbeatManager} whenever server activity is received.</p>
 *
 * <p>Most handlers convert DTO objects into virtual model objects through
 * {@link DTOVirtualMapper}, then invoke the appropriate {@link IView} callback.</p>
 */
public class ClientUpdateHandler implements Runnable {

    private final MessageServerQueue serverQueue;
    private final IView view;
    private final HeartbeatManager heartbeatManager;

    private final Map<Class<?>, HandleUpdateMessageMethod<?>> messageMethodMap;

    private volatile boolean running = true;

    /**
     * Creates a new client update handler.
     *
     * <p>The constructor initializes the message-handler map and registers handlers
     * for all supported server message types.</p>
     *
     * @param serverQueue the queue from which server messages are consumed
     * @param view the view notified when updates are received
     * @param heartbeatManager the heartbeat manager used to track server activity
     */
    public ClientUpdateHandler(MessageServerQueue serverQueue, IView view, HeartbeatManager heartbeatManager) {
        this.serverQueue = serverQueue;
        this.view = view;
        this.heartbeatManager = heartbeatManager;
        this.messageMethodMap = new HashMap<>();

        register(PlayerReconnectedUpdate.class, this::handle);
        register(NewPlayerConnectedUpdate.class, this::handle);
        register(GameLobbyListUpdate.class, this::handle);
        register(ChooseCardUpdate.class, this::handle);
        register(AcceptedConnectionUpdate.class, this::handle);
        register(StartGameUpdate.class, this::handle);
        register(SetPositionUpdate.class, this::handle);
        register(RoundEndedUpdate.class, this::handle);
        register(NewPlayerStateUpdate.class, this::handle);
        register(EndGameScoringUpdate.class, this::handle);
        register(ErrorSocketConnectionMessage.class, this::handle);
        register(ErrorGameMessage.class, this::handle);
        register(ErrorConnectionMessage.class, this::handle);
        register(PlayerInLobbyUpdate.class, this::handle);
        register(Pong.class, this::handle);
        register(EventEffectUpdate.class, this::handle);
        register(DatabaseScoringUpdate.class, this::handle);
        register(PlayerDisconnectedUpdate.class, this::handle);
        register(QuitFromLobbyUpdate.class, this::handle);
        register(ReconnectionWaitingUpdate.class, this::handle);
        register(ReconnectionAcceptedUpdate.class, this::handle);
        register(ErrorRmiConnectionMessage.class, this::handle);
        register(NewPlayerTurnUpdate.class, this::handle);
    }

    /**
     * Registers a handler for the specified server message type.
     *
     * @param clazz the class of the server message handled by the specified handler
     * @param handler the handler invoked when a message of the specified type is dispatched
     * @param <T> the concrete server message type
     */
    private <T extends ServerMessage> void register(Class<T> clazz, HandleUpdateMessageMethod<T> handler) {
        messageMethodMap.put(clazz, handler);
    }

    /**
     * Runs the message-consuming loop.
     *
     * <p>The method waits for server messages from the queue and dispatches each one
     * to the corresponding registered handler. If the thread is interrupted, the loop
     * terminates and the interrupted status is restored.</p>
     */
    @Override
    public void run() {
        while (running) {
            try {
                ServerMessage msg = serverQueue.take();
                dispatch(msg);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
                System.out.println("HANDLER INTERRUPTED");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Dispatches a server message to its registered handler.
     *
     * <p>If a handler exists for the message class, the heartbeat manager is notified
     * about server activity and the handler is invoked. If no handler is registered,
     * an error is printed.</p>
     *
     * @param msg the server message to dispatch
     * @param <T> the concrete server message type
     */
    @SuppressWarnings("unchecked")
    private <T extends ServerMessage> void dispatch(T msg) {
        HandleUpdateMessageMethod<T> handler =
                (HandleUpdateMessageMethod<T>) messageMethodMap.get(msg.getClass());

        if (handler != null) {
            heartbeatManager.notifyServerAlive();
            try {
                handler.handle(msg);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.err.println("No handler for " + msg.getClass());
        }
    }

    /**
     * Handles a notification that a new player has connected.
     *
     * @param update the update containing the newly connected player
     */
    private void handle(NewPlayerConnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getNewPlayer());
        view.onNewPlayerConnected(totem);
    }

    /**
     * Handles an update containing the available game lobbies.
     *
     * @param update the update containing the lobby list
     */
    private void handle(GameLobbyListUpdate update) {
        view.onConnectionToLobby(update.getGameList());
    }

    /**
     * Handles a choose-card update.
     *
     * <p>The player totem is converted to a virtual totem and the card DTOs are
     * converted to card identifiers before notifying the view.</p>
     *
     * @param update the choose-card update
     */
    private void handle(ChooseCardUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getPlayerTotem());

        List<CardId> cardIds = new ArrayList<>();
        for (CardDTO card : update.getChosenCard()) {
            cardIds.add(card.Id());
        }

        view.onChooseCard(totem, cardIds, update.getNewFoodPoints(), update.getNewPrestigePoints());
    }

    /**
     * Handles a connection-accepted update.
     *
     * <p>The heartbeat manager is started and the assigned totem is forwarded to the view.</p>
     *
     * @param update the accepted-connection update
     */
    private void handle(AcceptedConnectionUpdate update) {
        heartbeatManager.start();
        view.onAcceptedConnection(update.getTotem());
    }

    /**
     * Handles a reconnection-waiting update.
     *
     * <p>The heartbeat manager is started and the view is notified that the client is
     * waiting for reconnection activation.</p>
     *
     * @param update the reconnection-waiting update
     */
    private void handle(ReconnectionWaitingUpdate update) {
        heartbeatManager.start();
        view.onReconnectionWaiting();
    }

    /**
     * Handles a start-game update.
     *
     * @param update the update containing the initial game state
     */
    private void handle(StartGameUpdate update) {
        VirtualGameState gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onStartGame(gameState);
    }

    /**
     * Handles a set-position update.
     *
     * @param update the update containing the player totem and selected position
     */
    private void handle(SetPositionUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onSetPosition(totem, update.getPosition());
    }

    /**
     * Handles an end-of-round update.
     *
     * @param update the update containing the end-round state and round number
     */
    private void handle(RoundEndedUpdate update) {
        VirtualGameStateEndRound gameState =
                DTOVirtualMapper.convertTo(update.getGameStateDTO());

        view.onRoundEnded(gameState, update.getRoundNumber());
    }

    /**
     * Handles an update about a player's state change.
     *
     * @param update the update containing the player state and totem
     */
    private void handle(NewPlayerStateUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotemDTO());
        view.onNewPlayerState(update.getPlayerState(), totem);
    }

    /**
     * Handles the final scoring update at the end of the game.
     *
     * @param update the update containing the scoring results
     */
    private void handle(EndGameScoringUpdate update) {
        view.onEndGame(update.getScoringResultsDTO());
    }

    /**
     * Handles a socket connection error update.
     *
     * @param update the socket connection error update
     */
    private void handle(ErrorSocketConnectionMessage update) {
        view.onSocketConnectionError();
    }

    /**
     * Handles a game error update.
     *
     * @param update the update containing the game exception
     */
    private void handle(ErrorGameMessage update) {
        view.onGameException(update.getGameException());
    }

    /**
     * Handles a connection error update.
     *
     * @param update the update containing the connection exception
     */
    private void handle(ErrorConnectionMessage update) {
        view.onConnectionError(update.getConnectionException().getErrorType());
    }

    /**
     * Handles an update containing the players currently in the lobby.
     *
     * <p>Each player DTO is converted into a virtual totem and associated with its
     * current player state before notifying the view.</p>
     *
     * @param update the players-in-lobby update
     */
    private void handle(PlayerInLobbyUpdate update) {
        Map<VirtualTotem, PlayerState> virtualMap = new HashMap<>();

        for (PlayerInLobbyDTO dto : update.getPlayerInLobby()) {
            VirtualTotem totem = DTOVirtualMapper.convertTo(dto.totemDTO());
            virtualMap.put(totem, dto.playerState());
        }

        view.onShowPlayerInLobby(virtualMap);
    }

    /**
     * Handles an event-effect update.
     *
     * @param eventEffectUpdate the update containing the applied event and its effects
     */
    private void handle(EventEffectUpdate eventEffectUpdate) {
        view.onEventApplied(eventEffectUpdate.getEffectOnPlayers(), eventEffectUpdate.getEvent().Id());
    }

    /**
     * Handles a pong update from the server.
     *
     * @param pong the pong update
     */
    private void handle(Pong pong) {
        heartbeatManager.notifyPong();
    }

    /**
     * Handles a database scoring update.
     *
     * @param update the update containing leaderboard results
     */
    private void handle(DatabaseScoringUpdate update) {
        view.onDatabaseScoring(update.getScoringResults());
    }

    /**
     * Handles a player-reconnected update.
     *
     * @param update the update containing the reconnected player's totem
     */
    private void handle(PlayerReconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerReconnected(totem);
    }

    /**
     * Handles a player-disconnected update.
     *
     * @param update the update containing the disconnected player's totem and game phase
     */
    private void handle(PlayerDisconnectedUpdate update) {
        VirtualTotem totem = DTOVirtualMapper.convertTo(update.getTotem());
        view.onPlayerDisconnected(totem, update.getGamePhase());
    }

    /**
     * Handles a reconnection-accepted update.
     *
     * <p>The game state DTO is converted into a virtual game state and forwarded to
     * the view together with the reconnected player's totem.</p>
     *
     * @param update the reconnection-accepted update
     */
    private void handle(ReconnectionAcceptedUpdate update) {
        VirtualGameState gameState = DTOVirtualMapper.convertTo(update.getGameStateDTO());
        view.onPlayerReconnectionAccepted(update.getTotem(), gameState);
    }

    /**
     * Stops the message-consuming loop.
     *
     * <p>After this method is called, the loop exits after the current blocking wait
     * or after the next message is processed.</p>
     */
    public void stop() {
        running = false;
    }

    /**
     * Handles a quit-from-lobby update.
     *
     * <p>The heartbeat manager is stopped and the view is reset to the disconnected state.</p>
     *
     * @param update the quit-from-lobby update
     */
    private void handle(QuitFromLobbyUpdate update) {
        heartbeatManager.stop();
        view.onResetAfterDisconnection();
    }

    /**
     * Handles an update containing the new player turn order.
     *
     * @param update the update containing the player turn order
     */
    private void handle(NewPlayerTurnUpdate update) {
        view.onNewPlayerOrder(DTOVirtualMapper.convertTo(update.getPlayerTurns()));
    }

    /**
     * Handles an RMI connection error update.
     *
     * @param update the RMI connection error update
     */
    private void handle(ErrorRmiConnectionMessage update) {
        view.onRmiConnectionError();
    }
}