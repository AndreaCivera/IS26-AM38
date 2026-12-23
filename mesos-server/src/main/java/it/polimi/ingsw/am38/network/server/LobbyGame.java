package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.gamevent.event.*;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.connection.ConnectionBroadcaster;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.connection.TimeoutManager;
import it.polimi.ingsw.am38.network.gamevent.ClientActionApplier;
import it.polimi.ingsw.am38.network.gamevent.IEventHandlerMethod;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.request.IGameEventReceiver;
import it.polimi.ingsw.am38.network.server.rmi.RmiClientHandler;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Represents a single game lobby managed by the server.
 *
 * <p>A lobby receives {@link GameEvent} instances produced by socket and RMI client
 * handlers, stores them in an {@link EventQueue} and processes them sequentially in
 * its {@link #run()} loop. Player sessions are managed through a {@link SessionManager},
 * while game and lobby updates are sent to clients through a {@link ConnectionBroadcaster}.</p>
 *
 * <p>When the configured number of players is reached and all players are ready, the
 * lobby builds a {@link GameConfiguration} and starts the game through an
 * {@link IGameEventReceiver}. During the game, client timeouts are monitored through
 * a {@link TimeoutManager}.</p>
 *
 * <p>The lobby also handles connection, disconnection and reconnection flows for both
 * TCP socket clients and RMI clients.</p>
 */
public class LobbyGame implements Runnable {

    private final SessionManager sessionManager;
    private final EventQueue eventQueue;
    private final GameParameters gameParameters;
    private final IGameEventReceiver messageReceiver;
    private final ConnectionBroadcaster connectionBroadcaster;
    private volatile boolean gameStarted = false;
    private volatile TimeoutManager timeoutManager;

    private final LobbyGameManager lobbyGameManager;

    private final AtomicBoolean destroyed = new AtomicBoolean(false);
    private volatile Thread consumerThread;
    private volatile Future<?> consumerTask;

    private final Map<Class<? extends GameEvent>, IEventHandlerMethod<? extends GameEvent>> gameEventReceivers;

    /**
     * Creates a new lobby game with the specified parameters.
     *
     * <p>The constructor initializes the session manager, event queue, broadcaster,
     * event handlers and client action applier used to forward game actions to the
     * controller.</p>
     *
     * @param gameParameters the parameters identifying and configuring this lobby
     * @param lobbyGameManager the manager that owns this lobby
     */
    public LobbyGame(GameParameters gameParameters, LobbyGameManager lobbyGameManager) {
        this.lobbyGameManager = lobbyGameManager;
        this.sessionManager = new SessionManager();
        this.gameEventReceivers = new HashMap<>();
        initGameEventReceiver();
        this.connectionBroadcaster = new ConnectionBroadcaster(sessionManager);
        this.gameParameters = gameParameters;
        this.eventQueue = new EventQueue();
        this.messageReceiver = new ClientActionApplier(connectionBroadcaster, sessionManager);
    }

    /**
     * Registers a handler for the specified event type.
     *
     * @param clazz the class of the event handled by the specified handler
     * @param handler the handler invoked when an event of the specified type is dispatched
     * @param <E> the concrete event type
     */
    private <E extends GameEvent> void registerHandler(
            Class<E> clazz,
            IEventHandlerMethod<E> handler
    ) {
        gameEventReceivers.put(clazz, handler);
    }

    /**
     * Initializes the mapping between supported game event types and their handlers.
     */
    private void initGameEventReceiver() {
        gameEventReceivers.clear();

        registerHandler(AddSocketPlayer.class, this::addPlayer);
        registerHandler(ChooseCard.class, this::handleChooseCard);
        registerHandler(SetPosition.class, this::handleSetPosition);
        registerHandler(AddRmiPlayer.class, this::addPlayer);
        registerHandler(ReadyToPlay.class, this::setPlayerReady);
        registerHandler(ConnectSocketPlayer.class, this::connectLobby);
        registerHandler(ConnectRmiPlayer.class, this::connectLobby);
        registerHandler(PingEvent.class, this::playerConnectionAlive);
        registerHandler(PlayerDisconnected.class, this::handleDisconnection);
        registerHandler(PlayerReconnected.class, this::handleReconnection);
    }

    /**
     * Runs the lobby event-processing loop.
     *
     * <p>The method waits for events from the internal queue and dispatches each event
     * to the registered handler. The loop stops when the lobby is destroyed or its
     * thread is interrupted.</p>
     *
     * <p>Isolated client connection errors ({@link ConnectionException}, {@link RmiException},
     * {@link SocketException}) are logged or reported to the affected client without
     * terminating the lobby. Unexpected exceptions cause the lobby to be destroyed.</p>
     */
    @Override
    public void run() {
        consumerThread = Thread.currentThread();
        try {
            while (!destroyed.get() && !Thread.currentThread().isInterrupted()) {
                try {
                    GameEvent gameEvent = eventQueue.take();
                    if (destroyed.get()) {
                        break;
                    }
                    dispatch(gameEvent);
                } catch (InterruptedException e) {
                    if (!destroyed.get()) {
                        Thread.currentThread().interrupt();
                    }
                    break;
                } catch (ConnectionException e) {
                    System.err.println("Connection error in lobby "
                            + gameParameters.gameName() + ": " + e.getMessage());
                } catch (RmiException e) {
                    Callback callback = e.getCallback();
                    try {
                        callback.onError(new ConnectionException(e.getMessage(), e.getErrorType()));
                    } catch (Exception ex) {
                        System.err.println("Error sending request to RMI client: " + ex.getMessage());
                    }
                } catch (SocketException e) {
                    Socket socket = e.getSocket();
                    try {
                        PrintWriter out = new PrintWriter(
                                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                                true
                        );
                        out.println(ServerUpdateMapper.convertServerMessage(new ErrorConnectionMessage(new ConnectionException(e.getMessage(), e.getErrorType()))));
                        out.flush();
                    } catch (IOException ex) {
                        System.err.println("Error sending request to socket: " + ex.getMessage());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    destroyLobby();
                    break;
                }
            }
        } finally {
            consumerThread = null;
        }
    }

    /**
     * Indicates whether the lobby has enough ready players to start the game.
     *
     * @return {@code true} if the number of ready players is equal to the configured
     *         number of players, {@code false} otherwise
     */
    private boolean readyToStartGame() {
        return Objects.equals(sessionManager.readyToStartPlayers(), gameParameters.numberOfPlayers());
    }

    /**
     * Starts the game associated with this lobby.
     *
     * <p>The method creates a {@link GameConfiguration}, starts the controller through
     * the message receiver, initializes the timeout manager and marks all active
     * sessions as in game.</p>
     */
    private void startGame() {
        List<Totem> players = sessionManager.getAllTotems();

        GameConfiguration config = new GameConfiguration(
                gameParameters.numberOfPlayers(),
                new BigInteger(128, new Random()),
                gameParameters.gameName(),
                players
        );

        gameStarted = true;

        messageReceiver.startGame(config);

        try {
            timeoutManager = new TimeoutManager(
                    sessionManager,
                    new ConfigLoader("config.properties").getLong("network.client.inactive"),
                    this
            );
            timeoutManager.start();
        } catch (IOException e) {
            System.err.println("Could not load config file");
        }

        sessionManager.setAllInGame();
    }

    /**
     * Adds a socket-connected player to the lobby.
     *
     * <p>The method verifies that the game has not already started, that the lobby is
     * not full and that the selected player name and color are not already used. If
     * validation succeeds, a {@link PlayerSession} backed by a {@link TCPConnection}
     * is created and registered.</p>
     *
     * @param addSocketPlayer the event containing the socket player information
     * @throws SocketException if the player cannot be added to the lobby
     */
    private void addPlayer(AddSocketPlayer addSocketPlayer) {
        ColorType colorType = addSocketPlayer.getColor();
        String playerName = addSocketPlayer.getPlayerName();
        SocketClientHandler socketClientHandler = addSocketPlayer.getSocketClientHandler();

        Socket socket = socketClientHandler.getSocket();
        Totem totem = new Totem(playerName, colorType);

        if (gameStarted) {
            throw new SocketException("Game already started", socket, ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new SocketException("Lobby full of player", socket, ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.isAlreadyChosen(colorType, playerName)) {
            throw new SocketException("Player parameters already chosen", socket,
                    ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
        }

        PlayerSession session = new PlayerSession(
                totem,
                new TCPConnection(socket, socketClientHandler.getOut())
        );

        sessionManager.addPlayer(totem, session);
        socketClientHandler.acceptConnection(totem);
        connectionBroadcaster.updateNewPlayer(totem);
    }

    /**
     * Adds an RMI-connected player to the lobby.
     *
     * <p>The method verifies that the game has not already started, that the lobby is
     * not full and that the selected player name and color are not already used. If
     * validation succeeds, a {@link PlayerSession} backed by an {@link RMIConnection}
     * is created and registered.</p>
     *
     * @param addRmiPlayer the event containing the RMI player information
     * @throws RmiException if the player cannot be added to the lobby
     * @throws ConnectionException if the server-side connection request cannot be completed
     */
    private void addPlayer(AddRmiPlayer addRmiPlayer) {
        ColorType colorType = addRmiPlayer.getColor();
        String playerName = addRmiPlayer.getPlayerName();
        RmiClientHandler handler = addRmiPlayer.getRmiClientHandler();
        Callback callback = addRmiPlayer.getCallback();

        Totem totem = new Totem(playerName, colorType);

        if (gameStarted) {
            throw new RmiException("Game already started", callback, ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new RmiException("Lobby full of player", callback, ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.isAlreadyChosen(colorType, playerName)) {
            throw new RmiException("Player parameters already chosen", callback,
                    ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
        }

        try {
            PlayerSession session = new PlayerSession(
                    totem,
                    new RMIConnection(callback)
            );

            sessionManager.addPlayer(totem, session);
            handler.acceptConnection(totem, callback);

            connectionBroadcaster.updateNewPlayer(totem);

        } catch (Exception e) {
            throw new ConnectionException("Connection request invalid",
                    ConnectionErrorType.PLAYER_REQUEST_FAILED_SERVER_SIDE);
        }
    }

    /**
     * Marks a player session as alive after receiving a ping event.
     *
     * @param ping the ping event containing the player's totem
     */
    private void playerConnectionAlive(PingEvent ping) {
        Totem totem = ping.getTotem();
        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session != null && !session.isDisconnected()) {
            session.markClientAlive();
        }
    }

    /**
     * Handles a socket lobby connection request.
     *
     * <p>If the lobby has room and the game has not started, the socket handler is
     * associated with this lobby and receives the current lobby information.</p>
     *
     * @param e the socket connection event
     * @throws ConnectionException if the lobby cannot be joined
     */
    private void connectLobby(ConnectSocketPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new SocketException("Lobby full", e.getSocketClientHandler().getSocket(),
                    ConnectionErrorType.LOBBY_FULL);
        }

        if (gameStarted) {
            throw new SocketException("Game already started", e.getSocketClientHandler().getSocket(),
                    ConnectionErrorType.GAME_ALREADY_STARTED);
        }
        e.getSocketClientHandler().acceptLobby(this);
    }

    /**
     * Handles an RMI lobby connection request.
     *
     * <p>If the lobby has room and the game has not started, the RMI handler is
     * associated with this lobby and receives the current lobby information.</p>
     *
     * @param e the RMI connection event
     * @throws ConnectionException if the lobby cannot be joined
     */
    private void connectLobby(ConnectRmiPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new RmiException("Lobby full", e.getHandler().getCallback(),
                    ConnectionErrorType.LOBBY_FULL);
        }

        if (gameStarted) {
            throw new RmiException("Game already started", e.getHandler().getCallback(),
                    ConnectionErrorType.GAME_ALREADY_STARTED);
        }

        e.getHandler().acceptLobby(this);
    }

    /**
     * Marks a player as ready and starts the game if all required players are ready.
     *
     * @param e the ready-to-play event containing the player's totem
     */
    private void setPlayerReady(ReadyToPlay e) {
        Totem totem = e.getTotem();
        sessionManager.setPlayerState(totem, PlayerState.READY_TO_PLAY);

        connectionBroadcaster.updateReadyToPlay(totem);
        if (!gameStarted && readyToStartGame()) {
            synchronized (this) {
                if (!gameStarted && readyToStartGame()) {
                    gameStarted = true;
                    startGame();
                }
            }
        }
    }

    /**
     * Forwards a set-position event to the game controller.
     *
     * @param e the set-position event
     */
    private void handleSetPosition(SetPosition e) {
        messageReceiver.handle(e);
    }

    /**
     * Forwards a choose-card event to the game controller.
     *
     * @param e the choose-card event
     */
    private void handleChooseCard(ChooseCard e) {
        messageReceiver.handle(e);
    }

    /**
     * Forwards a player-disconnected event to the game controller.
     *
     * @param playerDisconnected the player-disconnected event
     */
    private void handleDisconnection(PlayerDisconnected playerDisconnected) {
        messageReceiver.handle(playerDisconnected);
    }

    /**
     * Forwards a player-reconnected event to the game controller.
     *
     * @param playerReconnected the player-reconnected event
     */
    private void handleReconnection(PlayerReconnected playerReconnected) {
        messageReceiver.handle(playerReconnected);
    }

    /**
     * Dispatches an event to its registered handler.
     *
     * <p>If no handler is registered for the event class, a warning is printed and
     * the event is ignored.</p>
     *
     * @param event the event to dispatch
     * @throws ConnectionException if a connection-related validation fails
     * @throws GameException if a game-related error occurs
     * @throws SocketException if a socket-related error occurs
     * @throws RmiException if an RMI-related error occurs
     */
    private void dispatch(GameEvent event)
            throws ConnectionException, GameException, SocketException, RmiException {

        IEventHandlerMethod<? extends GameEvent> handler =
                gameEventReceivers.get(event.getClass());

        if (handler == null) {
            System.err.println("[WARN] No handler for event: "
                    + event.getClass().getSimpleName());
            return;
        }

        dispatchSafe(event, handler);
    }

    /**
     * Invokes a registered event handler with the correct concrete event type.
     *
     * <p>The cast is unchecked because handlers are stored in a generic map keyed by
     * event class. The map is populated through {@link #registerHandler(Class, IEventHandlerMethod)},
     * which keeps the event type and handler type consistent.</p>
     *
     * @param event the event to handle
     * @param rawHandler the handler retrieved from the handler map
     * @param <E> the concrete event type expected by the handler
     * @throws ConnectionException if a connection-related validation fails
     * @throws GameException if a game-related error occurs
     * @throws SocketException if a socket-related error occurs
     * @throws RmiException if an RMI-related error occurs
     */
    @SuppressWarnings("unchecked")
    private <E extends GameEvent> void dispatchSafe(
            GameEvent event,
            IEventHandlerMethod<? extends GameEvent> rawHandler)
            throws ConnectionException, GameException, SocketException, RmiException {

        IEventHandlerMethod<E> handler = (IEventHandlerMethod<E>) rawHandler;
        handler.handle((E) event);
    }

    /**
     * Adds a game event to the internal processing queue.
     *
     * @param gameEvent the event to enqueue
     */
    public void addGameEvent(GameEvent gameEvent) {
        eventQueue.enqueue(gameEvent);
    }

    /**
     * Handles an external player disconnection notification.
     *
     * <p>If the game has already started, the player session is marked as disconnected
     * and a {@link PlayerDisconnected} event is enqueued. If the game has not started,
     * the player is removed from the lobby and the remaining clients are notified.</p>
     *
     * <p>If no active or reconnecting sessions remain after the disconnection, the
     * lobby is destroyed.</p>
     *
     * @param totem the totem of the disconnected player
     */
    public void onPlayerDisconnected(Totem totem) {
        if (gameStarted) {
            sessionManager.makePlayerDisconnected(totem);
            addGameEvent(new PlayerDisconnected(totem));
        } else {
            sessionManager.removePlayer(totem);
            connectionBroadcaster.updatePlayerDisconnected(new TotemDTO(totem), GamePhase.IN_LOBBY);
        }

        if (!sessionManager.isLobbyAlive()) {
            destroyLobby();
        }
    }

    /**
     * Stores the future representing this lobby's event-loop consumer task.
     * If the lobby was already destroyed before registration completed, the
     * task is cancelled immediately.
     *
     * @param consumerTask the future returned by submitting this lobby to the executor
     */
    void setConsumerTask(Future<?> consumerTask) {
        this.consumerTask = consumerTask;
        if (destroyed.get() && consumerTask != null) {
            consumerTask.cancel(true);
        }
    }

    /**
     * Indicates whether this lobby has been destroyed.
     *
     * @return {@code true} if {@link #destroyLobby()} has been executed
     */
    boolean isDestroyed() {
        return destroyed.get();
    }

    /**
     * Indicates whether the lobby's event-loop consumer thread is currently active.
     *
     * @return {@code true} while {@link #run()} is executing
     */
    boolean isConsumerRunning() {
        Thread target = consumerThread;
        return target != null && target.isAlive();
    }

    /**
     * Destroys this lobby once, stops its timeout scheduler, removes it from the
     * owning {@link LobbyGameManager}, and terminates its event-loop consumer
     * thread without interrupting unrelated caller threads.
     *
     * <p>This operation is idempotent.</p>
     */
    void destroyLobby() {
        if (!destroyed.compareAndSet(false, true)) {
            return;
        }

        System.out.println("[LOBBY] Destroying lobby: " + gameParameters.gameName());

        TimeoutManager tm = timeoutManager;
        if (tm != null) {
            tm.stop();
        }

        lobbyGameManager.removeLobby(gameParameters, this);

        Thread target = consumerThread;
        if (target != null && target != Thread.currentThread()) {
            target.interrupt();
        } else {
            Future<?> task = consumerTask;
            if (task != null && target == null) {
                task.cancel(true);
            }
        }
    }

    /**
     * Handles a player reconnection request.
     *
     * <p>The existing player session is updated with the provided connection. If the
     * game has already started, the session enters the pending reconnection state and
     * the turn machine is notified once. If the game has not started yet, the session
     * is restored to the waiting-for-play state.</p>
     *
     * <p>After the session is updated, the new connection is notified that the server
     * is waiting for reconnection activation.</p>
     *
     * @param totem the totem identifying the reconnecting player
     * @param newConnection the new connection to associate with the player session
     * @throws ConnectionException if the player session does not exist or the player
     *                             is already connected
     */
    public void onPlayerReconnected(Totem totem, IConnection newConnection) throws ConnectionException {
        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session == null) {
            throw new ConnectionException(
                    "Reconnection failed: player not found",
                    ConnectionErrorType.RECONNECTION_FAILED
            );
        }

        boolean shouldNotifyTurnMachine = false;

        synchronized (session) {
            if (!session.isDisconnected() && !session.isReconnectionPending()) {
                throw new ConnectionException(
                        "Player already connected",
                        ConnectionErrorType.RECONNECTION_FAILED
                );
            }

            if (gameStarted) {
                boolean wasAlreadyPending = session.isReconnectionPending();

                session.beginReconnectionPending(newConnection);

                shouldNotifyTurnMachine = !wasAlreadyPending;

            } else {
                session.setConnection(newConnection);
                session.setDisconnected(false);
                session.setReconnectionPending(false);
                session.setPlayerState(PlayerState.WAITING_FOR_PLAY);
                session.markClientAlive();
            }
        }

        if (shouldNotifyTurnMachine) {
            addGameEvent(new PlayerReconnected(totem));
        }

        newConnection.updatePlayerWaitingForReconnecting();
    }

    /**
     * Returns the current players registered in the lobby with their states.
     *
     * @return a snapshot list describing the players currently known by the lobby
     */
    public List<PlayerInLobbyDTO> getPlayers() {
        return sessionManager.getPlayerStateMap();
    }
}