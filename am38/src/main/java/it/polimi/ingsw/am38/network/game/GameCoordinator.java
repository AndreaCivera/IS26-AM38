package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.RMIConnectionHandler;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.connection.ConnectionBroadcaster;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.connection.TimeoutManager;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.server.RmiClientHandler;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.math.BigInteger;
import java.net.Socket;
import java.util.List;
import java.util.Random;

public class GameCoordinator implements LobbyGame {
    private SessionManager sessionManager;
    private EventQueue eventQueue;
    private final GameParameters gameParameters;
    private GameRoom gameRoom;
    private volatile boolean gameStarted = false;
    private TimeoutManager timeoutManager;

    public GameCoordinator(
            GameParameters gameParameters
    ) {
        this.gameParameters = gameParameters;
        this.eventQueue = new EventQueue();
        this.sessionManager = new SessionManager();
    }

    // =========================
    // GAME START
    // =========================

    private boolean readyToStartGame() {
        return sessionManager.readyToStart();
    }

    private void startGame() {
        List<Totem> players = sessionManager.getAllTotems();

        GameConfiguration config = new GameConfiguration(
                gameParameters.getNumberOfPlayers(),
                new BigInteger(128, new Random()),
                gameParameters.getGameName(),
                players
        );

        gameRoom = new GameRoom(
                eventQueue,
                new ConnectionBroadcaster(sessionManager),
                config,
                sessionManager
        );

        try {
            timeoutManager = new TimeoutManager(
                    sessionManager,
                    new ConfigLoader("config.properties").getLong("socket.timeout.ms"),
                    this
            );
            timeoutManager.start();
        } catch (IOException e) {
            System.out.println("Could not load config file");
        }

        sessionManager.setAllInGame();
        gameRoom.start();
    }

    // =========================
    // PLAYER JOIN
    // =========================

    @Override
    public void addPlayer(ColorType colorType, String playerName,
                          SocketClientHandler socketClientHandler)
            throws ConnectionException {

        Totem totem = new Totem(playerName, colorType);

        synchronized (this) {
            if (gameStarted) {
                throw new ConnectionException("Game already started",
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
                throw new ConnectionException("Lobby full of player",
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.isAlreadyChosen(colorType, playerName)) {
                throw new ConnectionException("Player parameters already chosen",
                        ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
            }

            Socket socket = socketClientHandler.getSocket();

            try {
                OutputStream outputStream = socket.getOutputStream();

                PlayerSession session = new PlayerSession(
                        totem,
                        new TCPConnection(socket, new PrintWriter(outputStream, true))
                );

                sessionManager.addPlayer(totem, session);

                // fuori da sessionManager, ma dentro lock coordinatore → consistente
                socketClientHandler.acceptConnection(eventQueue, totem);

            } catch (IOException e) {
                throw new ConnectionException("Connection request invalid",
                        ConnectionErrorType.PLAYER_REQUEST_FAILED_SERVER_SIDE);
            }
        }
    }

    @Override
    public void addPlayer(ColorType colorType, String playerName, RmiClientHandler rmiConnectionHandler, Callback callback) {
        Totem totem = new Totem(playerName, colorType);
        synchronized (this) {
            if (gameStarted) {
                throw new ConnectionException("Game already started",
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
                throw new ConnectionException("Lobby full of player",
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.isAlreadyChosen(colorType, playerName)) {
                throw new ConnectionException("Player parameters already chosen",
                        ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
            }

            try {

                PlayerSession session = new PlayerSession(
                        totem,
                        new RMIConnection(callback)
                );

                sessionManager.addPlayer(totem, session);

                // fuori da sessionManager, ma dentro lock coordinatore → consistente
                rmiConnectionHandler.acceptConnection(totem, eventQueue, callback);

            } catch (Exception e) {
                throw new ConnectionException("Connection request invalid",
                        ConnectionErrorType.PLAYER_REQUEST_FAILED_SERVER_SIDE);
            }
        }
    }

    // =========================
    // HEARTBEAT
    // =========================

    @Override
    public void playerConnectionAlive(Totem totem) {
        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session != null && !session.isDisconnected()) {
            session.markClientAlive();
        }
    }

    @Override
    public synchronized void connectLobby(SocketClientHandler handler) throws ConnectionException {
        if(sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
            throw new ConnectionException("Lobby full", ConnectionErrorType.LOBBY_FULL);
        }
        else handler.acceptLobby(this);
    }

    @Override
    public void connectLobby(RmiClientHandler handler) throws ConnectionException {

    }

    // =========================
    // READY STATE
    // =========================

    @Override
    public void setPlayerReady(Totem totem) {
        sessionManager.setPlayerState(totem, PlayerState.READY_TO_PLAY);
        if (!gameStarted && readyToStartGame()) {
            synchronized (this) {
                if (!gameStarted && readyToStartGame()) {
                    gameStarted = true;
                    startGame();
                }
            }
        }
    }

    @Override
    public synchronized void endGame() {
        if(gameStarted) {
            synchronized (this) {
                gameStarted = false;
                gameRoom.interrupt();
                eventQueue = new EventQueue();
                sessionManager = new SessionManager();
            }
        }
    }
}