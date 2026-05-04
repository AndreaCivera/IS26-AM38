package it.polimi.ingsw.am38.network.game;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.*;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LobbyGame implements Runnable {
    private SessionManager sessionManager;
    private EventQueue eventQueue;
    private final GameParameters gameParameters;
    private final IGameEventReceiver messageReceiver;
    private final ConnectionBroadcaster connectionBroadcaster;
    private boolean gameStarted = false;
    private TimeoutManager timeoutManager;
    private final Map<Class<? extends GameEvent>, IEventHandlerMethod<?>> gameEventReceivers;

    public LobbyGame(
            GameParameters gameParameters
    ) {
        this.sessionManager = new SessionManager();
        gameEventReceivers = new HashMap<>();
        this.connectionBroadcaster = new ConnectionBroadcaster(sessionManager);
        this.gameParameters = gameParameters;
        this.eventQueue = new EventQueue();
        this.messageReceiver = new ClientActionApplier(connectionBroadcaster, sessionManager);
    }

    private void initGameEventReceiver() {
        gameEventReceivers.clear();
        gameEventReceivers.put(AddSocketPlayer.class, (IEventHandlerMethod<AddSocketPlayer>) this::addPlayer);
        gameEventReceivers.put(ChooseCard.class, (IEventHandlerMethod<ChooseCard>) this::handleChooseCard);
        gameEventReceivers.put(SetPosition.class, (IEventHandlerMethod<SetPosition>) this::handleSetPosition);
        gameEventReceivers.put(AddRmiPlayer.class, (IEventHandlerMethod<AddRmiPlayer>) this::addPlayer);
        gameEventReceivers.put(ReadyToPlay.class, (IEventHandlerMethod<ReadyToPlay>) this::setPlayerReady);
        gameEventReceivers.put(ConnectSocketPlayer.class, (IEventHandlerMethod<ConnectSocketPlayer>) this::connectLobby );
        gameEventReceivers.put(ConnectRmiPlayer.class, (IEventHandlerMethod<ConnectRmiPlayer>) this::connectLobby );
        gameEventReceivers.put(PingEvent.class, (IEventHandlerMethod<PingEvent>) this::playerConnectionAlive);
    }
    @Override
    public void run() {
        try {
            GameEvent gameEvent = eventQueue.take();
            dispatch(gameEvent);

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        catch(ConnectionException e) {
            //TODO print error
        }
        catch(SocketException e){
            // TODO print error
        }


    }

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

        gameStarted = true;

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
    }

    private void addPlayer(AddSocketPlayer addSocketPlayer) {
        ColorType colorType = addSocketPlayer.getColor();
        String playerName  = addSocketPlayer.getPlayerName();
        SocketClientHandler socketClientHandler = addSocketPlayer.getSocketClientHandler();

        Socket socket = socketClientHandler.getSocket();

        Totem totem = new Totem(playerName, colorType);
        if (gameStarted) {
            throw new SocketException("Game already started",socket,
                    ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
            throw new SocketException("Lobby full of player",socket,
                    ConnectionErrorType.LOBBY_FULL);
        }

        if (sessionManager.isAlreadyChosen(colorType, playerName)) {
            throw new SocketException("Player parameters already chosen",socket,
                    ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
        }

            try {
                OutputStream outputStream = socket.getOutputStream();

                PlayerSession session = new PlayerSession(
                        totem,
                        new TCPConnection(socket, new PrintWriter(outputStream, true))
                );

                sessionManager.addPlayer(totem, session);

                // fuori da sessionManager, ma dentro lock coordinatore → consistente
                socketClientHandler.acceptConnection(totem);

            } catch (IOException e) {
                throw new ConnectionException("Connection request invalid",
                        ConnectionErrorType.PLAYER_REQUEST_FAILED_SERVER_SIDE);
            }
        }


    private void addPlayer(AddRmiPlayer addRmiPlayer) {
        ColorType colorType = addRmiPlayer.getColor();
        String playerName =  addRmiPlayer.getPlayerName();
        RmiClientHandler rmiConnectionHandler = addRmiPlayer.getRmiClientHandler();
        Callback callback = addRmiPlayer.getCallback();

        Totem totem = new Totem(playerName, colorType);
            if (gameStarted) {
                throw new RmiException("Game already started",callback,
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
                throw new RmiException("Lobby full of player",callback,
                        ConnectionErrorType.LOBBY_FULL);
            }

            if (sessionManager.isAlreadyChosen(colorType, playerName)) {
                throw new RmiException("Player parameters already chosen",callback,
                        ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
            }

            try {
                PlayerSession session = new PlayerSession(
                        totem,
                        new RMIConnection(callback)
                );

                sessionManager.addPlayer(totem, session);

                rmiConnectionHandler.acceptConnection(totem, callback);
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

    private void connectLobby(ConnectSocketPlayer connectSocketPlayer) throws ConnectionException {
        SocketClientHandler socketClientHandler = connectSocketPlayer.getSocketClientHandler();
        if(sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
            throw new SocketException("Lobby full", socketClientHandler.getSocket(),ConnectionErrorType.LOBBY_FULL);
        }
        else socketClientHandler.acceptLobby(this);
    }


    private void connectLobby(ConnectRmiPlayer connectRmiPlayer) throws ConnectionException {
        RmiClientHandler rmiClientHandler = connectRmiPlayer.getHandler();
        if(sessionManager.size() >= gameParameters.getNumberOfPlayers()) {
            throw new RmiException("Lobby full", rmiClientHandler.getCallback(),ConnectionErrorType.LOBBY_FULL);
        }
    }


    private void setPlayerReady(ReadyToPlay readyToPlay) {
        Totem totem = readyToPlay.getTotem();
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


    public synchronized void endGame() {
        if(gameStarted) {
            synchronized (this) {
                gameStarted = false;
                eventQueue = new EventQueue();
                sessionManager = new SessionManager();
            }
        }
    }

    private void handleSetPosition(SetPosition setPosition) {
        messageReceiver.handle(setPosition);
    }

    private void handleChooseCard(ChooseCard chooseCard) {
        messageReceiver.handle(chooseCard);
    }

    @SuppressWarnings("unchecked")
    private void dispatch(GameEvent event) throws ConnectionException, GameException, SocketException, RmiException{
        IEventHandlerMethod<GameEvent> handler =
                (IEventHandlerMethod<GameEvent>) gameEventReceivers.get(event.getClass());

        if (handler == null) {
            System.err.println("[WARN] No handler for event: "
                    + event.getClass().getSimpleName());
            return;
        }

        handler.handle(event);
    }

    public void addGameEvent(GameEvent gameEvent) {
        eventQueue.enqueue(gameEvent);
    }


}