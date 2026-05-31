package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.connection.ConnectionBroadcaster;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.connection.TimeoutManager;
import it.polimi.ingsw.am38.network.game.gamevent.ClientActionApplier;
import it.polimi.ingsw.am38.network.game.gamevent.IEventHandlerMethod;
import it.polimi.ingsw.am38.network.game.gamevent.event.*;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.request.IGameEventReceiver;
import it.polimi.ingsw.am38.network.server.LobbyGameManager;
import it.polimi.ingsw.am38.network.server.RmiClientHandler;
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

    private <E extends GameEvent> void registerHandler(
            Class<E> clazz,
            IEventHandlerMethod<E> handler
    ) {
        gameEventReceivers.put(clazz, handler);
    }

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
        registerHandler(PlayerReconnected.class, this::handleReconnetion);
    }

    @Override
    public void run() {
        while (true) {
            try {
                GameEvent gameEvent = eventQueue.take();
                dispatch(gameEvent);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (SocketException e) {
                Socket socket = e.getSocket();
                try{
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    out.println(new ErrorConnectionMessage(new ConnectionException(e.getMessage(), e.getErrorType())));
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

    private boolean readyToStartGame() {
        return sessionManager.readyToStartPlayers() == gameParameters.numberOfPlayers();
    }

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
                    new ConfigLoader("config.properties").getLong("socket.timeout.ms"),
                    this
            );
            timeoutManager.start();
        } catch (IOException e) {
            System.err.println("Could not load config file");
        }

        sessionManager.setAllInGame();
    }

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

    private void playerConnectionAlive(PingEvent ping) {
        Totem totem = ping.getTotem();
        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session != null && !session.isDisconnected()) {
            session.markClientAlive();
        }

    }

    private void connectLobby(ConnectSocketPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new SocketException("Lobby full", e.getSocketClientHandler().getSocket(),
                    ConnectionErrorType.LOBBY_FULL);
        }
        e.getSocketClientHandler().acceptLobby(this);
    }

    private void connectLobby(ConnectRmiPlayer e) throws ConnectionException {
        if (sessionManager.size() >= gameParameters.numberOfPlayers()) {
            throw new RmiException("Lobby full", e.getHandler().getCallback(),
                    ConnectionErrorType.LOBBY_FULL);
        }
        e.getHandler().acceptLobby(this);
    }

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

    private void handleSetPosition(SetPosition e) {
        messageReceiver.handle(e);
    }

    private void handleChooseCard(ChooseCard e) {
        messageReceiver.handle(e);
    }

    private void handleDisconnection(PlayerDisconnected playerDisconnected) {
       messageReceiver.handle(playerDisconnected);
    }

    private void handleReconnetion(PlayerReconnected playerReconnected) {
        messageReceiver.handle(playerReconnected);
    }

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

    public void addGameEvent(GameEvent gameEvent) {
        eventQueue.enqueue(gameEvent);
    }

    public synchronized void endGame() {
        if (gameStarted) {
            gameStarted = false;
            eventQueue = new EventQueue();
            sessionManager = new SessionManager();
        }
    }

    public void onPlayerDisconnected(Totem totem){

        if (gameStarted) {
            sessionManager.makePlayerDisconnected(totem);
            addGameEvent(new PlayerDisconnected(totem));
        } else {
            sessionManager.removePlayer(totem);
            System.out.println("[WARN] Player disconnected");
            connectionBroadcaster.updatePlayerDisconnected(new TotemDTO(totem), GamePhase.IN_LOBBY);
        }

        if (!sessionManager.isLobbyAlive()) {
            destroyLobby();
        }
    }


    private void destroyLobby() {
        System.out.println("[LOBBY] Destroying lobby: " + gameParameters.gameName());

        // interrompi il thread
        Thread.currentThread().interrupt();

        if (timeoutManager != null) {
            timeoutManager.stop();
        }

        // rimuovi dal manager
        lobbyGameManager.removeLobby(gameParameters);
    }
    public void onSocketPlayerReconnected(
            Totem totem,
            SocketClientHandler socketClientHandler
    ) throws ConnectionException {

        TCPConnection newConnection = new TCPConnection(
                socketClientHandler.getSocket(),
                socketClientHandler.getOut()
        );

        onPlayerReconnected(totem, newConnection);
    }

    public void onRmiPlayerReconnected(
            Totem totem,
            Callback callback
    ) throws ConnectionException {

        RMIConnection newConnection = new RMIConnection(callback);

        onPlayerReconnected(totem, newConnection);
    }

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

            /*
             * Caso normale:
             * - disconnected == true  -> player era disconnesso e ora rientra
             *
             * Caso tollerato:
             * - disconnected == false && reconnectionPending == true
             *   significa che aveva già fatto reconnect tecnico ma non è ancora stato attivato.
             *   In questo caso aggiorniamo comunque la connessione.
             *
             * Caso NON valido:
             * - disconnected == false && reconnectionPending == false
             *   significa che il player è già attivo.
             */
            if (!session.isDisconnected() && !session.isReconnectionPending()) {
                throw new ConnectionException(
                        "Player already connected",
                        ConnectionErrorType.RECONNECTION_FAILED
                );
            }

            if (gameStarted) {
                boolean wasAlreadyPending = session.isReconnectionPending();

                /*
                 * Reconnect tecnico:
                 * - aggiorna la connessione
                 * - disconnected = false
                 * - reconnectionPending = true
                 * - PlayerState = WAITING_RECONNECTION
                 *
                 * Il player NON riceve ancora broadcast normali.
                 */
                session.beginReconnectionPending(newConnection);

                /*
                 * Evita di mettere duplicati nella queue se il player
                 * fa reconnect più volte mentre è già pending.
                 */
                shouldNotifyTurnMachine = !wasAlreadyPending;

            } else {
                /*
                 * Se la partita non è iniziata, puoi riattivarlo subito in lobby.
                 */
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

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public List<PlayerInLobbyDTO> getPlayers(){return sessionManager.getPlayerStateMap(); }
}
