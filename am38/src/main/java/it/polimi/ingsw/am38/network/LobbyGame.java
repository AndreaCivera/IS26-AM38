package it.polimi.ingsw.am38.network;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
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
import it.polimi.ingsw.am38.network.server.LobbyGameManager;
import it.polimi.ingsw.am38.network.server.rmi.RmiClientHandler;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.Socket;
import java.util.*;

/**
 * Represents a single game lobby that accepts client events and runs the lobby/game loop.
 *
 * <p>A {@code LobbyGame} is Runnable and processes {@link GameEvent} instances produced
 * by client handlers (socket/RMI). It maintains player sessions via {@link SessionManager},
 * broadcasts updates through {@link ConnectionBroadcaster}, and pushes client events into an
 * {@link EventQueue} for sequential processing. When all players are ready the lobby starts
 * the actual game by creating a {@link GameConfiguration} and forwarding it to the
 * {@link IGameEventReceiver} (controller).</p>
 *
 * <p>The class also handles reconnection flows and uses {@link TimeoutManager} to detect
 * client timeouts during a started game.</p>
 */
public class LobbyGame implements Runnable {

    private SessionManager sessionManager;
    private EventQueue eventQueue;
    private GameParameters gameParameters;
    private IGameEventReceiver messageReceiver;
    private ConnectionBroadcaster connectionBroadcaster;
    private boolean gameStarted = false;
    private TimeoutManager timeoutManager;

    private final LobbyGameManager lobbyGameManager;


    private Map<Class<? extends GameEvent>, IEventHandlerMethod<? extends GameEvent>> gameEventReceivers;

    /**
     * Constructs a LobbyGame for the given parameters and registers internal event handlers.
     *
     * @param gameParameters the parameters that identify this lobby (number of players, name)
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
     * Registers a handler for a specific GameEvent subtype.
     *
     * @param clazz the event class
     * @param handler the handler to invoke for the event
     * @param <E> the event type
     */
    private <E extends GameEvent> void registerHandler(
            Class<E> clazz,
            IEventHandlerMethod<E> handler
    ) {
        gameEventReceivers.put(clazz, handler);
    }

    /**
     * Initializes the map of supported game event receivers and their handlers.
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
        registerHandler(PlayerDisconnected.class,this::handleDisconnection);
        registerHandler(PlayerReconnected.class, this::handleReconnection);
    }

    /**
     * Main loop: takes events from the internal {@link EventQueue} and dispatches them.
     *
     * <p>The loop exits if the thread is interrupted. I/O-related socket exceptions are
     * handled by sending an error message back to the socket if possible. Unexpected
     * exceptions destroy the lobby.</p>
     */
    @Override
    public void run() {
        while (true) {
            try {
                GameEvent gameEvent = eventQueue.take();
                dispatch(gameEvent);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
            catch (ConnectionException e) {
                System.err.println("Connection error: " + e.getMessage());
                break;
            }
            catch (RmiException e) {
                Callback callback = e.getCallback();
                try {
                    callback.onError(new ConnectionException(e.getMessage(), e.getErrorType()));
                } catch (Exception ex) {
                    System.err.println("Error sending request to RMI client: " + ex.getMessage());
                }
            }
            catch (SocketException e) {
                Socket socket = e.getSocket();
                try{
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(ServerUpdateMapper.convertServerMessage(new ErrorConnectionMessage(new ConnectionException(e.getMessage(), e.getErrorType()))));
                    out.flush();
                } catch (IOException ex) {
                    System.err.println("Error sending request to socket: " + ex.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
                destroyLobby();
            }
        }
    }

    /**
     * Checks if the lobby has enough ready players to start the game.
     *
     * @return true if ready player count equals configured number of players
     */
    private boolean readyToStartGame() {
        return sessionManager.readyToStartPlayers() == gameParameters.numberOfPlayers();
    }

    /**
     * Starts the actual game: builds a {@link GameConfiguration}, notifies the controller,
     * starts the {@link TimeoutManager} and sets all sessions to IN_GAME.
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
     * Handles adding a socket-connected player to the lobby.
     *
     * <p>Validates lobby capacity and uniqueness of name/color, creates a {@link PlayerSession}
     * that wraps a {@link TCPConnection}, registers it in {@link SessionManager} and notifies
     * connected clients about the new player.</p>
     *
     * @param addSocketPlayer event describing the player to add
     */
    private void addPlayer(AddSocketPlayer addSocketPlayer) {
        ColorType colorType = addSocketPlayer.getColor();
        String playerName  = addSocketPlayer.getPlayerName();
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
     * Handles adding an RMI-connected player to the lobby.
     *
     * <p>Similar validation is performed as for socket players. On success the player's
     * session is created with a {@link RMIConnection}.</p>
     *
     * @param addRmiPlayer event describing the RMI player to add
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
     * Marks a player's session as alive when a ping is received.
     *
     * @param ping the ping event
     */
    private void playerConnectionAlive(PingEvent ping) {
        Totem totem = ping.getTotem();
        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session != null && !session.isDisconnected()) {
            session.markClientAlive();
        }

    }

    /**
     * Handles a connect request for a socket client by validating capacity and returning the lobby info.
     *
     * @param e the connect socket player event
     * @throws ConnectionException on capacity or validation errors
     */
    private void connectLobby(ConnectSocketPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new SocketException("Lobby full", e.getSocketClientHandler().getSocket(),
                    ConnectionErrorType.LOBBY_FULL);
        }

        if(gameStarted) {
            throw new SocketException("Game already started", e.getSocketClientHandler().getSocket(),
                    ConnectionErrorType.GAME_ALREADY_STARTED);
        }
        e.getSocketClientHandler().acceptLobby(this);
    }

    /**
     * Handles a connect request for an RMI client by validating capacity and returning the lobby info.
     *
     * @param e the connect RMI player event
     * @throws ConnectionException on capacity or validation errors
     */
    private void connectLobby(ConnectRmiPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new RmiException("Lobby full", e.getHandler().getCallback(),
                    ConnectionErrorType.LOBBY_FULL);
        }

        if(gameStarted) {
            throw new RmiException("Game already started", e.getHandler().getCallback(),
                    ConnectionErrorType.GAME_ALREADY_STARTED);
        }

        e.getHandler().acceptLobby(this);
    }

    /**
     * Sets a player as ready and triggers the startGame flow if all players are ready.
     *
     * @param e the ReadyToPlay event containing the player's totem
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
     * Forwards a SetPosition event to the message receiver/controller.
     *
     * @param e the event containing the position change
     */
    private void handleSetPosition(SetPosition e) {
        messageReceiver.handle(e);
    }

    /**
     * Forwards a ChooseCard event to the message receiver/controller.
     *
     * @param e the choose-card event
     */
    private void handleChooseCard(ChooseCard e) {
        messageReceiver.handle(e);
    }

    /**
     * Handles player disconnection by forwarding the event to the controller.
     *
     * @param playerDisconnected the disconnection event
     */
    private void handleDisconnection(PlayerDisconnected playerDisconnected) {
        messageReceiver.handle(playerDisconnected);
    }

    /**
     * Handles a reconnection event by forwarding it to the controller.
     *
     * @param playerReconnected the reconnection event
     */
    private void handleReconnection(PlayerReconnected playerReconnected) {
        messageReceiver.handle(playerReconnected);
    }

    /**
     * Dispatches the given GameEvent to its registered handler.
     *
     * @param event the event to dispatch
     * @throws ConnectionException if a connection-related validation fails
     * @throws GameException if a game logic error occurs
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
     * Ends the current game and resets lobby state structures to allow reuse.
     *
     * <p>This method resets the internal EventQueue and SessionManager.</p>
     */
    public synchronized void endGame() {
        if (gameStarted) {
            gameStarted = false;
            eventQueue = new EventQueue();
            sessionManager = new SessionManager();
        }
    }

    /**
     * Handles a player disconnection (triggered externally).
     *
     * <p>If the game is started the session is marked disconnected and a PlayerDisconnected event
     * is enqueued. If the game has not started the player is removed from the session manager
     * and other clients are notified that the player left the lobby.</p>
     *
     * <p>If no sessions remain the lobby is destroyed.</p>
     *
     * @param totem the disconnected player's totem
     */
    public void onPlayerDisconnected(Totem totem){
        if (gameStarted) {
            sessionManager.makePlayerDisconnected(totem);
            addGameEvent(new PlayerDisconnected(totem));
        } else {
            System.out.println("Ciao");
            sessionManager.removePlayer(totem);
            connectionBroadcaster.updatePlayerDisconnected(new TotemDTO(totem), GamePhase.IN_LOBBY);
        }

        if (!sessionManager.isLobbyAlive()) {
            destroyLobby();
        }
    }


    /**
     * Destroys this lobby: logs the removal, interrupts the running thread and
     * stops the timeout manager if present, then requests removal from the manager.
     */
    private void destroyLobby() {
        System.out.println("[LOBBY] Destroying lobby: " + gameParameters.gameName());

        Thread.currentThread().interrupt();

        if (timeoutManager != null) {
            timeoutManager.stop();
        }

        lobbyGameManager.removeLobby(gameParameters);
    }

    /**
     * Handles the reconnection flow for a player by updating the underlying PlayerSession
     * with a new {@link IConnection}, updating reconnection flags and enqueuing a
     * {@link PlayerReconnected} event when required.
     *
     * @param totem the player's totem used to identify the session
     * @param newConnection the new connection to associate with the session
     * @throws ConnectionException if the reconnection cannot be performed (player not found or already connected)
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
     * Returns the current list of players and their lobby states.
     *
     * @return a snapshot list of {@link PlayerInLobbyDTO} representing players in the lobby
     */
    public List<PlayerInLobbyDTO> getPlayers(){return sessionManager.getPlayerStateMap(); }
}