package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.database.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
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
 * Handles the TCP socket communication for a single connected client.
 *
 * <p>This class reads JSON-serialized {@link ClientMessage} instances from the client
 * socket, deserializes them with Jackson and dispatches them to the appropriate
 * handler methods. Client requests are translated into lobby or game events and
 * forwarded to the associated {@link LobbyGame}.</p>
 *
 * <p>The handler keeps track of the selected lobby and of the {@link Totem} assigned
 * to the connected player. It also supports reconnection by creating a new
 * {@link TCPConnection} and passing it to the lobby reconnection flow.</p>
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
     * Creates a new client handler for the specified socket.
     *
     * <p>The input and output streams are initialized from the socket, and the map of
     * supported client message handlers is populated.</p>
     *
     * @param socket the socket connected to the client
     * @param lobbyGameManager the manager used to retrieve and manage lobby games
     * @throws Exception if the socket streams cannot be initialized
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
     * Runs the client-handling loop.
     *
     * <p>The method reads one line at a time from the socket, deserializes each line
     * into a {@link ClientMessage} and dispatches it to the registered handler. If the
     * socket is closed or an error occurs, the player is disconnected from the lobby
     * when applicable and the socket resources are cleaned up.</p>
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
        } catch (SocketException e) {
            System.out.println("Connessione chiusa dal client: " + socket);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            System.out.println("CLEANUP CALLED");
            if (lobbyGame != null && totem != null) {
                lobbyGame.onPlayerDisconnected(totem);
            }
            cleanup();
        }
    }

    /**
     * Registers the handler methods for all supported client message types.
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
        handleMap.put(DBScoringMessage.class, (HandleClientTCPMessageMethod<DBScoringMessage>) this::handleDBScoring);
    }

    /**
     * Handles a request to add a player to the selected lobby.
     *
     * <p>The handler must already be associated with a lobby and must not already
     * have an assigned player totem. If the request is valid, an {@link AddSocketPlayer}
     * event is added to the lobby.</p>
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
     * Handles a ready-to-play message from the client.
     *
     * <p>If the handler is associated with both a lobby and a player, a
     * {@link ReadyToPlay} event is added to the lobby.</p>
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
     * Handles a ping message received from the client.
     *
     * <p>If the handler is associated with both a lobby and a player, a
     * {@link PingEvent} is added to the lobby.</p>
     *
     * @param ping the ping message received from the client
     */
    private void handlePing(Ping ping) {
        if (totem != null && lobbyGame != null) {
            lobbyGame.addGameEvent(new PingEvent(totem));
        }
    }

    /**
     * Handles a request to set the player's position.
     *
     * <p>If the player and lobby are available, a {@link SetPosition} event is added
     * to the lobby with the requested position.</p>
     *
     * @param msg the message containing the requested position
     */
    private void handleSetPosition(SetPositionMessage msg) {
        checkPlayer();

        lobbyGame.addGameEvent(
                new SetPosition(totem, msg.getPosition())
        );
    }

    /**
     * Handles a choose-card request from the client.
     *
     * <p>If the player and lobby are available, a {@link ChooseCard} event containing
     * the selected character and building cards is added to the lobby.</p>
     *
     * @param msg the message containing the selected cards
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
     * Handles a request to select a lobby game.
     *
     * <p>If this handler is not already associated with a player, the requested lobby
     * is retrieved from the {@link LobbyGameManager} and a {@link ConnectSocketPlayer}
     * event is added to it. The lobby association is completed later through
     * {@link #acceptLobby(LobbyGame)}.</p>
     *
     * @param msg the message containing the lobby identifier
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
     * Handles a player reconnection request.
     *
     * <p>The target lobby is retrieved, a new {@link TCPConnection} is created using
     * the current socket and output writer, and the lobby is notified through its
     * reconnection flow. The handler state is then updated with the reconnecting
     * player and lobby.</p>
     *
     * @param message the reconnection message containing the player totem and game id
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
     * Sends the list of available lobby games to the client.
     *
     * @param msg the request message
     */
    private void handleShowGameMessage(ShowGameLobbyMessage msg) {
        ServerMessage response = new GameLobbyListUpdate(
                lobbyGameManager.getAllGamesAsList()
        );
        out.println(ServerUpdateMapper.convertServerMessage(response));
    }

    /**
     * Adds a new lobby game using the parameters provided by the client.
     *
     * @param message the message containing the new lobby parameters
     */
    private void handleAddNewGame(AddNewGameLobbyMessage message) {
        lobbyGameManager.addNewGameLobby(message.getGameParameters());
    }

    /**
     * Sends the list of players in the currently selected lobby to the client.
     *
     * @param message the request message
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
     * Dispatches a client message to the corresponding registered handler.
     *
     * <p>If no handler is registered for the message class, a warning is printed and
     * no further action is performed.</p>
     *
     * @param message the client message to dispatch
     * @param <T> the concrete type of the client message
     * @throws Exception if the selected handler throws an exception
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
     * Verifies that this handler is associated with a lobby but not yet with a player.
     *
     * @throws ConnectionException if no lobby is associated with this handler or if a
     *                             player is already assigned
     */
    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
        if (totem != null) {
            throw new ConnectionException(
                    "Player already in lobby",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }
    }

    /**
     * Verifies that this handler is associated with both a player and a lobby.
     *
     * @throws ConnectionException if the player or lobby association is missing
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
     * Closes the client socket if it is still open.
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
     * Stores the totem assigned to the connected player.
     *
     * @param totem the totem assigned to the player
     */
    public synchronized void acceptConnection(Totem totem) {
        this.totem = totem;
    }

    /**
     * Stores the selected lobby and sends the current lobby player list to the client.
     *
     * @param lobbyGame the selected lobby game
     */
    public synchronized void acceptLobby(LobbyGame lobbyGame) {
        this.lobbyGame = lobbyGame;

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        ServerMessage msg = new PlayerInLobbyUpdate(players);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    /**
     * Sends a connection error message to the client.
     *
     * @param e the connection exception to report
     */
    private void handleConnectionError(ConnectionException e) {
        ServerMessage msg = new ErrorConnectionMessage(e);
        out.println(ServerUpdateMapper.convertServerMessage(msg));
    }

    /**
     * Handles a request to quit from the current game.
     *
     * <p>If no lobby is associated with this handler, an error response is sent to the
     * client. Otherwise, the current player is disconnected from the lobby when present,
     * the local lobby and player references are cleared, and a quit confirmation update
     * is sent to the client.</p>
     *
     * @param message the quit request message
     */
    private void handleQuit(QuitFromGameMessage message) {
        if (lobbyGame == null) {
            ServerMessage serverMessage = new ErrorConnectionMessage(
                    new ConnectionException(
                            "Quit invalid command",
                            ConnectionErrorType.QUIT_INVALID
                    )
            );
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
     * Retrieves leaderboard results from the database and sends them to the client.
     *
     * <p>The method obtains a database connection, queries the leaderboard through
     * {@link GameResultDAO} and sends the result as a {@link DatabaseScoringUpdate}.
     * If an error occurs, a database connection failure is sent to the client.</p>
     *
     * @param message the database scoring request containing the number of entries to retrieve
     */
    private void handleDBScoring(DBScoringMessage message) {
        GameResultDAO gameResultDAO;

        try {
            Connection connection = DBManager.getInstance().getConnection();
            gameResultDAO = new GameResultDAO(connection);
            ServerMessage serverMessage = new DatabaseScoringUpdate(
                    gameResultDAO.getLeaderboard(message.getNumOfPlayer())
            );
            out.println(ServerUpdateMapper.convertServerMessage(serverMessage));

        } catch (Exception e) {
            handleConnectionError(new ConnectionException(
                    "DB connection failed",
                    ConnectionErrorType.DB_CONNECTION_FAILURE
            ));
        }
    }

    /**
     * Returns the socket associated with this client handler.
     *
     * @return the client socket
     */
    public Socket getSocket() {
        return socket;
    }

    /**
     * Returns the writer used to send messages to the client.
     *
     * @return the output writer associated with the client socket
     */
    public PrintWriter getOut() {
        return out;
    }
}