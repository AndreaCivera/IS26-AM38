package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.connection.ConnectionBroadcaster;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.connection.TimeoutManager;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class GameCoordinator implements LobbyGame {
    private final SessionManager sessionManager;
    private final EventQueue eventQueue;
    private final GameParameters gameParameters;
    private GameRoom gameRoom;
    private volatile boolean gameStarted = false;
    private TimeoutManager timeoutManager;

    public GameCoordinator(
            SessionManager sessionManager,
            EventQueue eventQueue,
            GameParameters gameParameters
    ) {
        this.sessionManager = sessionManager;
        this.eventQueue = eventQueue;
        this.gameParameters = gameParameters;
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
                gameParameters.getGameId(),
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
                    new ConfigLoader("config.properties").getLong("socket.timeout.ms")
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

    // =========================
    // READY STATE
    // =========================

    @Override
    public void setPlayerReady(Totem totem) {

        sessionManager.setPlayerState(totem, PlayerState.READY_TO_PLAY);

        // Double-check locking corretto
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
    public void endGame() {
        if(gameStarted) {
            synchronized (this) {
                gameStarted = false;
                timeoutManager.stop();
                gameRoom.interrupt();
            }
        }
    }
}