package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.database.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.LobbyGame;
import it.polimi.ingsw.am38.network.gamevent.event.*;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.update.TCPConnection;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.sql.Connection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles a single socket-connected client for the server.
 *
 * <p>This runnable reads JSON-serialized {@link ClientMessage} objects from the connected
 * socket, dispatches them to appropriate handlers, and converts server updates back to
 * the client using {@link ServerUpdateMapper}. It adapts socket-level requests into
 * {@link LobbyGame} events and maintains the assigned {@link Totem} and {@link LobbyGame}
 * references for the connected player.</p>
 *
 * <p>The handler also supports reconnection flows by creating a new {@link TCPConnection}
 * and notifying the lobby via {@link LobbyGame#onPlayerReconnected}.</p>
 */
public class SocketClientHandler implements Runnable {

    private final Map<Class<?>, HandleClientTCPMessageMethod<?>> handleMap;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;

    private final LobbyGameManager lobbyGameManager;

    private LobbyGame lobbyGame;
    private Totem totem;

    /**
     * Creates a new handler for the given client socket and lobby manager.
     *
     * @param socket the client socket
     * @param lobbyGameManager the manager used to lookup and manage lobby games
     * @throws Exception if initialization of IO streams fails
     */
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

    /**
     * Main loop: reads lines from the socket, deserializes them to {@link ClientMessage},
     * dispatches to handlers and performs cleanup on socket close or error.
     */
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

    /**
     * Registers handlers for each supported {@link ClientMessage} subtype.
     */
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

    /**
     * Handles an AddPlayer request by creating and enqueuing an {@link AddSocketPlayer} event.
     *
     * @param msg the add-player message received from the client
     */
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

    /**
     * Handles a ReadyToPlay request by enqueuing a {@link ReadyToPlay} event for this player.
     *
     * @param msg the ready-to-play message
     */
    private void handleReady(ReadyToPlayMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new ReadyToPlay(totem)
        );
    }

    /**
     * Handles an incoming ping from the client by enqueuing a {@link PingEvent}.
     *
     * @param ping the ping message
     */
    private void handlePing(Ping ping) {
        if (totem != null && lobbyGame != null) {
            lobbyGame.addGameEvent(new PingEvent(totem));
        }
    }

    /**
     * Handles a SetPosition request by enqueuing a {@link SetPosition} event.
     *
     * @param msg the set-position message containing the desired index
     */
    private void handleSetPosition(SetPositionMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new SetPosition(totem, msg.getPosition())
        );
    }

    /**
     * Handles a ChooseCard request by enqueuing a {@link ChooseCard} event.
     *
     * @param msg the choose-card message with selected cards
     */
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

    /**
     * Handles a SelectLobby request: verifies not already connected and requests the lobby.
     *
     * @param msg the select-lobby message containing the lobby id
     */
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

    /**
     * Handles a reconnection request by creating a new {@link TCPConnection} and notifying the lobby.
     *
     * @param message the reconnection message containing totem and game id
     */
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

    /**
     * Sends the list of configured games to the client as a {@link GameLobbyListUpdate}.
     *
     * @param msg the request message (not used)
     */
    private void handleShowGameMessage(ShowGameLobbyMessage msg) {
        ServerMessage response = new GameLobbyListUpdate(
                lobbyGameManager.getAllGamesAsList()
        );
        out.println(ServerUpdateMapper.convertServerMessage(response));
    }

    /**
     * Adds a new game lobby via the {@link LobbyGameManager}.
     *
     * @param message the add-new-game message containing parameters
     */
    private void handleAddNewGame(AddNewGameLobbyMessage message) {
        lobbyGameManager.addNewGameLobby(message.getGameParameters());
    }

    /**
     * Sends the list of players currently in the lobby to the client.
     *
     * @param message the request message (not used)
     */
    private void handleShowPlayerInLobby(ShowPlayerInLobbyMessage message) {
        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        for (PlayerInLobbyDTO p : players) {
            System.out.println(p);
        }

        ServerMessage msg = new PlayerInLobbyUpdate(players);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    /**
     * Dispatches a deserialized {@link ClientMessage} to the matching handler method.
     *
     * @param message the received client message
     * @param <T> message subtype
     * @throws Exception if a handler throws an exception (propagated to caller)
     */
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

    /**
     * Validates that a lobby has been selected for this connection.
     *
     * @throws ConnectionException if no lobby is associated with this handler
     */
    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
        if(totem != null){
            throw new ConnectionException("Player already in lobby", ConnectionErrorType.PLAYER_ALREADY_CONNECTED);
        }
    }

    /**
     * Validates that this handler currently represents a ready player with an assigned totem and lobby.
     *
     * @throws ConnectionException if player is not ready
     */
    private void checkPlayer() {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    /**
     * Cleans up resources associated with this client: closes the socket and logs the shutdown.
     */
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

    /**
     * Accepts a successful connection and associates a {@link Totem} with this handler.
     *
     * @param totem the assigned totem for the connected player
     */
    public synchronized void acceptConnection(Totem totem) {
        this.totem = totem;
    }

    /**
     * Accepts the lobby selection and sends the current player list back to the client.
     *
     * @param lobbyGame the selected lobby
     */
    public synchronized void acceptLobby(LobbyGame lobbyGame) {
        this.lobbyGame = lobbyGame;

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        ServerMessage msg = new PlayerInLobbyUpdate(players);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    /**
     * Sends an error response to the client describing the provided {@link ConnectionException}.
     *
     * @param e the connection exception to report
     */
    private void handleConnectionError(ConnectionException e) {
        ServerMessage msg = new ErrorConnectionMessage(e);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    /**
     * Handles a quit request by scheduling a {@link PlayerDisconnected} event and notifying the client.
     *
     * @param message the quit message
     */
    private void handleQuit(QuitFromGameMessage message) {
        if(lobbyGame == null){
            ServerMessage serverMessage = new ErrorConnectionMessage(new ConnectionException("Quit invalid command", ConnectionErrorType.QUIT_INVALID));
            out.println(ServerUpdateMapper.convertServerMessage(serverMessage));
            return;
        }

        if (totem != null) {
            lobbyGame.onPlayerDisconnected(totem);
        }

        lobbyGame = null;
        totem = null;
        ServerMessage serverMessage = new QuitFromLobbyUpdate();
        out.println(ServerUpdateMapper.convertServerMessage(serverMessage));
    }

    /**
     * Retrieves leaderboard scoring from the database and sends it to the client.
     *
     * @param message the DB scoring request containing the number of top players to fetch
     */
    private void handleDBScoring(DBScoringMessage message) {
        GameResultDAO gameResultDAO;

        try{
            Connection connection = DBManager.getInstance().getConnection();
            gameResultDAO = new GameResultDAO(connection);
            ServerMessage serverMessage = new DatabaseScoringUpdate(gameResultDAO.getLeaderboard(message.getNumOfPlayer()));
            out.println(ServerUpdateMapper.convertServerMessage(serverMessage));

        } catch (Exception e) {
            handleConnectionError(new ConnectionException("DB connection failed", ConnectionErrorType.DB_CONNECTION_FAILURE));
        }
    }

    /**
     * Returns the raw socket associated with this handler.
     *
     * @return the client {@link Socket}
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * Returns the print writer used to send messages to the client.
     *
     * @return the {@link PrintWriter} for outgoing messages
     */
    public PrintWriter getOut() {
        return out;
    }
}