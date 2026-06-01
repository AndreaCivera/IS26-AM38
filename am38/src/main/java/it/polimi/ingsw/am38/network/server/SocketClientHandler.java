package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.database.ConnectionDBHandler;
import it.polimi.ingsw.am38.database.GameResultDAO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.game.gamevent.event.*;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.update.TCPConnection;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SocketClientHandler implements Runnable {

    private final Map<Class<?>, HandleClientTCPMessageMethod<?>> handleMap;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;

    private final LobbyGameManager lobbyGameManager;

    private LobbyGame lobbyGame;
    private Totem totem;

    public SocketClientHandler(Socket socket, LobbyGameManager lobbyGameManager) throws Exception {
        this.socket = socket;
        this.lobbyGameManager = lobbyGameManager;

        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        this.handleMap = new HashMap<>();
        initHandlers();

        this.totem = null;
        this.lobbyGame = null;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ClientMessage clientMessage = mapper.readValue(msg, ClientMessage.class);
                    dispatch(clientMessage);
                } catch (ConnectionException e) {
                    handleConnectionError(e);
                }
            }
        }
        catch (SocketException e) {
            System.out.println("Connessione chiusa dal client: " + socket);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        finally {
            System.out.println("CLEANUP CALLED");
            if (lobbyGame != null && totem != null) {
                lobbyGame.onPlayerDisconnected(totem);
            }
            cleanup();
        }
    }

    private void initHandlers() {
        handleMap.put(AddPlayerMessage.class, (HandleClientTCPMessageMethod<AddPlayerMessage>) this::handleAddPlayer);
        handleMap.put(ReadyToPlayMessage.class, (HandleClientTCPMessageMethod<ReadyToPlayMessage>) this::handleReady);
        handleMap.put(Ping.class, (HandleClientTCPMessageMethod<Ping>) this::handlePing);
        handleMap.put(SetPositionMessage.class, (HandleClientTCPMessageMethod<SetPositionMessage>) this::handleSetPosition);
        handleMap.put(ChooseCardMessage.class, (HandleClientTCPMessageMethod<ChooseCardMessage>) this::handleChooseCard);
        handleMap.put(SelectLobbyGameMessage.class, (HandleClientTCPMessageMethod<SelectLobbyGameMessage>) this::handleSelectLobby);
        handleMap.put(AddNewGameLobbyMessage.class, (HandleClientTCPMessageMethod<AddNewGameLobbyMessage>) this::handleAddNewGame);
        handleMap.put(ShowGameLobbyMessage.class, (HandleClientTCPMessageMethod<ShowGameLobbyMessage>) this::handleShowGameMessage);
        handleMap.put(ShowPlayerInLobbyMessage.class, (HandleClientTCPMessageMethod<ShowPlayerInLobbyMessage>) this::handleShowPlayerInLobby);
        handleMap.put(ReconnectMessage.class, (HandleClientTCPMessageMethod<ReconnectMessage>) this::handleReconnection);
        handleMap.put(QuitFromGameMessage.class, (HandleClientTCPMessageMethod<QuitFromGameMessage>) this::handleQuit);
        handleMap.put(DBScoringMessage.class, (HandleClientTCPMessageMethod<DBScoringMessage>) this::handleDBScoring );
    }

    private void handleAddPlayer(AddPlayerMessage msg) {
        checkLobby();

        lobbyGame.addGameEvent(
                new AddSocketPlayer(
                        msg.getColor(),
                        msg.getPlayerName(),
                        this
                )
        );
    }

    private void handleReady(ReadyToPlayMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ReadyToPlay(totem)
        );
    }

    private void handlePing(Ping ping) {
        if (totem != null && lobbyGame != null) {
            lobbyGame.addGameEvent(new PingEvent(totem));
        }
    }

    private void handleSetPosition(SetPositionMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new SetPosition(totem, msg.getPosition())
        );
    }

    private void handleChooseCard(ChooseCardMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ChooseCard(
                        totem,
                        msg.getCharacterCard(),
                        msg.getBuildingCard()
                )
        );
    }

    private void handleSelectLobby(SelectLobbyGameMessage msg) {
        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }

        try {
            LobbyGame lobby = lobbyGameManager.getGameById(msg.getLobbyId());

            lobby.addGameEvent(
                    new ConnectSocketPlayer(this)
            );

        } catch (ConnectionException e) {
            handleConnectionError(e);
        }
    }

    private void handleReconnection(ReconnectMessage message) {
        try {
            LobbyGame lobby = lobbyGameManager.getGameById(message.getGameId());
            Totem reconnectingTotem = message.getTotem();

            TCPConnection newConnection = new TCPConnection(socket, out);

            lobby.onPlayerReconnected(reconnectingTotem, newConnection);

            this.lobbyGame = lobby;
            this.totem = reconnectingTotem;

            System.out.println("[RECONNECT] "
                    + reconnectingTotem.getPlayerName()
                    + " technically reconnected, waiting activation");

        } catch (ConnectionException e) {
            handleConnectionError(e);
        }
    }

    private void handleShowGameMessage(ShowGameLobbyMessage msg) {
        ServerMessage response = new GameLobbyListUpdate(
                lobbyGameManager.getAllGamesAsList()
        );
        out.println(ServerUpdateMapper.convertServerMessage(response));
    }

    private void handleAddNewGame(AddNewGameLobbyMessage message) {
        lobbyGameManager.addNewGameLobby(message.getGameParameters());
    }

    private void handleShowPlayerInLobby(ShowPlayerInLobbyMessage message) {
        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        for (PlayerInLobbyDTO p : players) {
            System.out.println(p);
        }

        ServerMessage msg = new PlayerInLobbyUpdate(players);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    @SuppressWarnings("unchecked")
    private <T extends ClientMessage> void dispatch(T message) throws Exception {
        HandleClientTCPMessageMethod<T> handler =
                (HandleClientTCPMessageMethod<T>) handleMap.get(message.getClass());

        if (handler != null) {
            handler.handle(message);
        } else {
            System.out.println("[WARN] No handler for " + message.getClass().getSimpleName());
        }
    }

    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    private void checkPlayer() {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    private void cleanup() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            System.out.println("[Socket] Closed: " + totem);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public synchronized void acceptConnection(Totem totem) {
        this.totem = totem;
    }

    public synchronized void acceptLobby(LobbyGame lobbyGame) {
        this.lobbyGame = lobbyGame;

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        ServerMessage msg = new PlayerInLobbyUpdate(players);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    private void handleConnectionError(ConnectionException e) {
        ServerMessage msg = new ErrorConnectionMessage(e);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    private void handleQuit(QuitFromGameMessage message) {
        if(lobbyGame == null){
            ServerMessage serverMessage = new ErrorConnectionMessage(new ConnectionException("Quit invalid command", ConnectionErrorType.QUIT_INVALID));
            out.println(ServerUpdateMapper.convertServerMessage(serverMessage));
            return;
        }

        if (lobbyGame != null && totem != null) {
            lobbyGame.onPlayerDisconnected(totem);
        }

        lobbyGame = null;
        totem = null;
        ServerMessage serverMessage = new QuitFromLobbyUpdate();
        out.println(ServerUpdateMapper.convertServerMessage(serverMessage));
    }

    private void handleDBScoring(DBScoringMessage message) {
        GameResultDAO gameResultDAO;

        try{

            Connection connection = new ConnectionDBHandler().getConnection();
            gameResultDAO = new GameResultDAO(connection);
            ServerMessage serverMessage = new DatabaseScoringUpdate(gameResultDAO.getLeaderboard(message.getNumOfPlayer()));
            out.println(ServerUpdateMapper.convertServerMessage(serverMessage));

        } catch (SQLException e) {
            handleConnectionError(new ConnectionException("DB connection failed", ConnectionErrorType.DB_CONNECTION_FAILURE));
        }
    }
    public Socket getSocket() {
        return socket;
    }

    public PrintWriter getOut() {
        return out;
    }
}