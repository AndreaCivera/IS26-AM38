package it.polimi.ingsw.am38.network.server.rmi;

import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.database.*;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.server.LobbyGame;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.gamevent.event.*;
import it.polimi.ingsw.am38.network.server.LobbyGameManager;
import it.polimi.ingsw.am38.network.update.RMIConnection;

import java.rmi.RemoteException;
import java.sql.Connection;
import java.util.List;

/**
 * Handles the server-side RMI communication for a single client.
 *
 * <p>This class implements {@link ClientToServer} and receives remote method calls
 * from an RMI client. It keeps track of the selected lobby, the associated player
 * {@link Totem} and the client {@link Callback}. Client commands are translated into
 * lobby or game events and forwarded to the corresponding {@link LobbyGame}.</p>
 *
 * <p>Access to mutable connection-related state is synchronized through an internal
 * lock in order to keep lobby, totem and callback updates consistent.</p>
 */
public class RmiClientHandler implements ClientToServer {

    private final LobbyGameManager lobbyGameManager;

    private LobbyGame lobbyGame;
    private Totem totem;
    private Callback callback;

    private final Object lock = new Object();

    /**
     * Creates a new RMI client handler associated with the specified lobby manager.
     *
     * @param lobbyGameManager the manager used to retrieve and manage lobby games
     */
    protected RmiClientHandler(LobbyGameManager lobbyGameManager) {
        this.lobbyGameManager = lobbyGameManager;
        this.lobbyGame = null;
        this.totem = null;
        this.callback = null;
    }

    /**
     * Represents a remote callback operation that may throw a {@link RemoteException}.
     */
    @FunctionalInterface
    private interface CallbackCall {

        /**
         * Executes the callback operation.
         *
         * @throws RemoteException if the remote callback invocation fails
         */
        void call() throws RemoteException;
    }

    /**
     * Executes a callback operation and handles remote invocation failures.
     *
     * <p>If a {@link RemoteException} occurs, the client is treated as disconnected
     * and the disconnection handling logic is invoked.</p>
     *
     * @param action the callback operation to execute
     */
    private void safeCallback(CallbackCall action) {
        try {
            action.call();
        } catch (RemoteException e) {
            handleDisconnection(e);
        }
    }

    /**
     * Handles a client disconnection detected during a remote operation.
     *
     * <p>If this handler is associated with both a lobby and a player totem, a
     * {@link PlayerDisconnected} event is added to the current lobby.</p>
     *
     * @param e the exception that caused the disconnection handling
     */
    private void handleDisconnection(Exception e) {
        System.err.println("⚠ Client disconnesso (RMI)");
        e.printStackTrace();
        LobbyGame currentLobby;
        Totem currentTotem;
        synchronized (lock) {
            currentLobby = lobbyGame;
            currentTotem = totem;
        }
        if (currentLobby != null && currentTotem != null) {
            currentLobby.addGameEvent(new PlayerDisconnected(currentTotem));
        }
    }

    /**
     * Returns the list of available game lobbies.
     *
     * @return a list containing the parameters of all available games
     */
    @Override
    public List<GameParameters> getGames() {
        return lobbyGameManager.getAllGamesAsList();
    }

    /**
     * Selects the lobby game identified by the specified name.
     *
     * <p>The provided callback is stored for future server-to-client notifications.
     * If the handler is already associated with a player, a connection exception is
     * thrown. If the requested lobby cannot be found, an error is sent to the client
     * callback.</p>
     *
     * @param gameName the name or identifier of the lobby game to select
     * @param callback the callback used to notify the client
     * @throws ConnectionException if the client is already connected as a player
     */
    @Override
    public void selectLobbyGame(String gameName, Callback callback)
            throws ConnectionException {

        synchronized (lock) {
            if (totem != null) {
                throw new ConnectionException(
                        "Already connected",
                        ConnectionErrorType.PLAYER_ALREADY_CONNECTED
                );
            }
            this.callback = callback;
        }

        try {
            LobbyGame lobby = lobbyGameManager.getGameById(gameName);
            lobby.addGameEvent(new ConnectRmiPlayer(this));

        } catch (ConnectionException e) {
            safeCallback(() -> callback.onError(e));
        }
    }

    /**
     * Requests the addition of a new player to the selected lobby.
     *
     * @param color the color chosen by the player
     * @param name the name chosen by the player
     * @throws ConnectionException if no lobby is selected or if the handler is already
     *                             associated with a player
     */
    @Override
    public void addPlayer(ColorType color, String name)
            throws ConnectionException {

        LobbyGame currentLobby;
        Callback currentCallback;
        synchronized (lock) {
            checkLobby();
            currentLobby = this.lobbyGame;
            currentCallback = this.callback;
        }

        currentLobby.addGameEvent(
                new AddRmiPlayer(name, this, color, currentCallback)
        );
    }

    /**
     * Marks the current player as ready to play by adding a {@link ReadyToPlay} event
     * to the selected lobby.
     *
     * @throws ConnectionException if the player is not associated with a lobby or game
     */
    @Override
    public void readyToPlay() throws ConnectionException {
        LobbyGame currentLobby = null;
        Totem currentTotem = null;
        ConnectionException error = null;

        synchronized (lock) {
            try {
                checkPlayer();
                currentLobby = this.lobbyGame;
                currentTotem = this.totem;
            } catch (ConnectionException e) {
                error = e;
            }
        }

        if (error != null) {
            handleConnectionError(error);
            return;
        }

        currentLobby.addGameEvent(new ReadyToPlay(currentTotem));
    }

    /**
     * Verifies that this handler is associated with both a player and a lobby.
     *
     * @throws ConnectionException if the player is not currently associated with a game
     */
    private void checkPlayer() throws ConnectionException {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    /**
     * Requests a position change for the current player.
     *
     * <p>If the handler is associated with a player and a lobby, a {@link SetPosition}
     * event is added to the lobby.</p>
     *
     * @param position the selected position
     */
    @Override
    public void setPosition(Integer position) {
        LobbyGame currentLobby;
        Totem currentTotem;
        synchronized (lock) {
            currentLobby = this.lobbyGame;
            currentTotem = this.totem;
        }
        if (currentLobby != null && currentTotem != null) {
            currentLobby.addGameEvent(new SetPosition(currentTotem, position));
        }
    }

    /**
     * Sends the cards chosen by the current player to the lobby.
     *
     * <p>If the handler is associated with a player and a lobby, a {@link ChooseCard}
     * event is added to the lobby.</p>
     *
     * @param characterCards the selected character cards
     * @param buildingCards the selected building cards
     */
    @Override
    public void chooseCard(List<CardDTO> characterCards,
                           List<CardDTO> buildingCards) {

        LobbyGame currentLobby;
        Totem currentTotem;
        synchronized (lock) {
            currentLobby = this.lobbyGame;
            currentTotem = this.totem;
        }
        if (currentLobby != null && currentTotem != null) {
            currentLobby.addGameEvent(
                    new ChooseCard(currentTotem, characterCards, buildingCards)
            );
        }
    }

    /**
     * Handles a ping received from the client.
     *
     * <p>If the handler is associated with a player and a lobby, a {@link PingEvent}
     * is added to the lobby.</p>
     */
    @Override
    public void ping() {
        LobbyGame currentLobby;
        Totem currentTotem;
        synchronized (lock) {
            currentLobby = this.lobbyGame;
            currentTotem = this.totem;
        }
        if (currentLobby != null && currentTotem != null) {
            currentLobby.addGameEvent(new PingEvent(currentTotem));
        }
    }

    /**
     * Adds a new game lobby to the server.
     *
     * @param game the parameters of the lobby to add
     */
    @Override
    public void addNewGameLobby(GameParameters game) {
        lobbyGameManager.addNewGameLobby(game);
    }

    /**
     * Sends the list of players in the selected lobby to the client.
     *
     * @throws ConnectionException if the client is not associated with a valid lobby
     */
    @Override
    public void showPlayerInLobby()
            throws ConnectionException {

        LobbyGame currentLobby;
        Callback currentCallback;
        synchronized (lock) {
            if (this.lobbyGame == null) {
                throw new ConnectionException(
                        "Not connected to lobby",
                        ConnectionErrorType.PLAYER_NOT_IN_GAME
                );
            }
            currentLobby = this.lobbyGame;
            currentCallback = this.callback;
        }

        List<PlayerInLobbyDTO> players = currentLobby.getPlayers();
        if (currentCallback != null) {
            safeCallback(() -> currentCallback.onSelectedLobby(players));
        }
    }

    /**
     * Reconnects a player to an existing lobby using a new RMI callback.
     *
     * <p>A new {@link RMIConnection} is created from the provided callback and passed
     * to the lobby reconnection flow. The handler state is then updated with the new
     * callback, player totem and lobby reference.</p>
     *
     * @param totem the totem identifying the player to reconnect
     * @param gameId the identifier of the lobby game
     * @param callback the new callback to use for client notifications
     * @throws ConnectionException if the lobby cannot be found or if the callback is missing
     */
    @Override
    public void reconnect(Totem totem, String gameId, Callback callback)
            throws ConnectionException {

        LobbyGame lobby = lobbyGameManager.getGameById(gameId);

        if (callback == null) {
            throw new ConnectionException(
                    "Reconnection failed: missing RMI callback",
                    ConnectionErrorType.RECONNECTION_FAILED
            );
        }

        RMIConnection newConnection = new RMIConnection(callback);

        lobby.onPlayerReconnected(totem, newConnection);

        synchronized (lock) {
            this.callback = callback;
            this.totem = totem;
            this.lobbyGame = lobby;
        }

        System.out.println("[RMI RECONNECT] "
                + totem.getPlayerName()
                + " technically reconnected, waiting activation");
    }

    /**
     * Verifies that this handler is associated with a lobby and not already associated
     * with a player.
     *
     * @throws ConnectionException if no lobby is selected or if a player is already
     *                             associated with this handler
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
     * Indicates whether this handler is currently associated with both a player and a lobby.
     *
     * @return {@code true} if both the player totem and lobby reference are available,
     *         {@code false} otherwise
     */
    private boolean isPlayerReady() {
        synchronized (lock) {
            return totem != null && lobbyGame != null;
        }
    }

    /**
     * Accepts a player connection by storing the assigned totem and callback.
     *
     * @param totem the totem assigned to the connected player
     * @param callback the callback used to notify the client
     */
    public void acceptConnection(Totem totem, Callback callback) {
        synchronized (lock) {
            this.totem = totem;
            this.callback = callback;
        }
    }

    /**
     * Accepts the selected lobby and sends the current lobby players to the client.
     *
     * @param lobbyGame the selected lobby game
     */
    public void acceptLobby(LobbyGame lobbyGame) {
        Callback currentCallback;
        synchronized (lock) {
            this.lobbyGame = lobbyGame;
            currentCallback = this.callback;
        }

        if (currentCallback != null) {
            safeCallback(() ->
                    currentCallback.onSelectedLobby(lobbyGame.getPlayers())
            );
        }
    }

    /**
     * Returns the callback currently associated with this handler.
     *
     * @return the current callback, or {@code null} if no callback is available
     */
    public Callback getCallback() {
        synchronized (lock) {
            return callback;
        }
    }

    /**
     * Requests to quit from the current game.
     *
     * <p>If the handler is associated with a player, the lobby is notified about the
     * player disconnection. The local lobby and totem references are then cleared and
     * the client is notified through {@link Callback#onQuitGame()}.</p>
     *
     * @throws ConnectionException if the handler is not associated with a lobby
     */
    @Override
    public void quitFromGame() throws ConnectionException {
        LobbyGame currentLobby;
        Totem currentTotem;
        Callback currentCallback;

        synchronized (lock) {
            if (this.lobbyGame == null) {
                throw new ConnectionException(
                        "Quit invalid command",
                        ConnectionErrorType.QUIT_INVALID
                );
            }

            currentLobby = this.lobbyGame;
            currentTotem = this.totem;
            currentCallback = this.callback;

            this.lobbyGame = null;
            this.totem = null;
        }

        if (currentTotem != null) {
            currentLobby.onPlayerDisconnected(currentTotem);
        }

        if (currentCallback != null) {
            safeCallback(currentCallback::onQuitGame);
        }
    }

    /**
     * Retrieves leaderboard results from the database and sends them to the client.
     *
     * <p>The method opens a database connection through {@link DBManager}, creates a
     * {@link GameResultDAO}, retrieves leaderboard entries and sends the result using
     * the provided callback. If an error occurs, a database connection failure is sent
     * to the client callback.</p>
     *
     * @param numOfPlayer the maximum number of leaderboard entries to retrieve
     * @param callbackDB the callback used to send the leaderboard results to the client
     */
    public void handleDBScoring(Integer numOfPlayer, Callback callbackDB) {
        try {
            List<GameResultEntry> gameResultEntries = DBManager.getLeaderboard(numOfPlayer);
            safeCallback(() -> callbackDB.onScoringDatabase(gameResultEntries));
        } catch (Exception e) {
            safeCallback(() -> callbackDB.onError(new ConnectionException(
                    "DB connection failed",
                    ConnectionErrorType.DB_CONNECTION_FAILURE
            )));
        }
    }

    /**
     * Sends a connection error to the client callback.
     *
     * @param e the connection exception to send to the client
     */
    private void handleConnectionError(ConnectionException e) {
        Callback currentCallback = getCallback();
        if (currentCallback != null) {
            safeCallback(() -> currentCallback.onError(e));
        }
    }
}