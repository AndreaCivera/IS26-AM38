package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.database.*;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.LobbyGame;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.gamevent.event.*;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.servermessage.QuitFromLobbyUpdate;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.network.update.RMIConnection;

import java.rmi.RemoteException;
import java.sql.Connection;
import java.util.List;

public class RmiClientHandler implements ClientToServer {

    private final LobbyGameManager lobbyGameManager;

    private LobbyGame lobbyGame;
    private Totem totem;
    private Callback callback;

    private final Object lock = new Object();

    /**
     * Creates a new RMI client handler with reference to the {@link LobbyGameManager}.
     *
     * @param lobbyGameManager the manager used to lookup and manage lobby games
     */
    protected RmiClientHandler(LobbyGameManager lobbyGameManager) {
        this.lobbyGameManager = lobbyGameManager;
        this.lobbyGame = null;
        this.totem = null;
        this.callback = null;
    }

    // =========================
    // SAFE CALLBACK UTILS
    // =========================

    @FunctionalInterface
    private interface CallbackCall {
        void call() throws RemoteException;
    }

    /**
     * Executes the provided callback action and handles {@link RemoteException}.
     *
     * <p>When a {@link RemoteException} occurs the client is treated as disconnected
     * and the appropriate disconnect logic is invoked.</p>
     *
     * @param action the callback action to execute
     */
    private void safeCallback(CallbackCall action) {
        try {
            action.call();
        } catch (RemoteException e) {
            handleDisconnection(e);
        }
    }

    /**
     * Handles client disconnection detected during a callback or other remote call.
     *
     * <p>This method logs the event and schedules a {@link PlayerDisconnected} event
     * to the current {@link LobbyGame} if a totem and lobby are assigned.</p>
     *
     * @param e the exception that caused the disconnection handling
     */
    private void handleDisconnection(Exception e) {
        System.err.println("⚠ Client disconnesso (RMI)");
        e.printStackTrace();
        synchronized (lock) {
            if (lobbyGame != null && totem != null) {
                lobbyGame.addGameEvent(new PlayerDisconnected(totem));
            }
        }
    }

    /**
     * Returns a snapshot list of available game configurations.
     *
     * @return list of {@link GameParameters} available on the server
     */
    @Override
    public List<GameParameters> getGames() {
        return lobbyGameManager.getAllGamesAsList();
    }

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
            safeCallback(() ->
                    callback.onError(new ConnectionException(
                            "Game not found",
                            ConnectionErrorType.GAME_LOBBY_NOT_FOUND
                    ))
            );
        }
    }

    /**
     * Requests adding a new player in the currently selected lobby.
     *
     * @param color the player's chosen color
     * @param name the player's chosen name
     * @throws ConnectionException if the client is not connected to a lobby or is already connected as a player
     */
    @Override
    public void addPlayer(ColorType color, String name)
            throws ConnectionException {

        checkLobby();
        ensureNotConnected();

        lobbyGame.addGameEvent(
                new AddRmiPlayer(name, this, color, callback)
        );
    }

    /**
     * Marks the player as ready to play by dispatching a {@link ReadyToPlay} event.
     *
     * @throws ConnectionException if the player is not ready/connected
     */
    @Override
    public void readyToPlay() throws ConnectionException {
        synchronized (lock) {
            try{
                checkPlayer();
            }
            catch(ConnectionException e){
                handleConnectionError(e);
            }
        }

        lobbyGame.addGameEvent(new ReadyToPlay(totem));
    }

    private void checkPlayer() throws ConnectionException {
        if (totem == null || lobbyGame == null) {
            throw new ConnectionException(
                    "Player not ready",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    /**
     * Requests a position change for the player by adding a {@link SetPosition} event.
     *
     * @param position the desired position index
     */
    @Override
    public void setPosition(Integer position) {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(new SetPosition(totem, position));
        }
    }

    /**
     * Sends the chosen character and building cards from the client to the lobby as a {@link ChooseCard} event.
     *
     * @param characterCards list of character card DTOs
     * @param buildingCards list of building card DTOs
     */
    @Override
    public void chooseCard(List<CardDTO> characterCards,
                           List<CardDTO> buildingCards) {

        if (isPlayerReady()) {
            lobbyGame.addGameEvent(
                    new ChooseCard(totem, characterCards, buildingCards)
            );
        }
    }

    /**
     * Handles a ping from the client by enqueuing a {@link PingEvent}.
     */
    @Override
    public void ping() {
        if (isPlayerReady()) {
            lobbyGame.addGameEvent(new PingEvent(totem));
        }
    }

    /**
     * Adds a new lobby game to the server via {@link LobbyGameManager}.
     *
     * @param game the game parameters for the new lobby
     */
    @Override
    public void addNewGameLobby(GameParameters game) {
        lobbyGameManager.addNewGameLobby(game);
    }

    /**
     * Requests the list of players in the currently selected lobby and sends it to the client via callback.
     *
     * @throws ConnectionException if the client is not associated with a lobby
     */
    @Override
    public void showPlayerInLobby()
            throws ConnectionException {

        List<PlayerInLobbyDTO> players = lobbyGame.getPlayers();

        safeCallback(() -> callback.onSelectedLobby(players)
        );
    }

    /**
     * Attempts to reconnect a player to a lobby using the provided {@link Totem} and game id.
     *
     * <p>This method replaces the old RMI callback with a new {@link RMIConnection} and
     * instructs the {@link LobbyGame} to process the reconnection. The player activation
     * is performed later by the lobby flow.</p>
     *
     * @param totem the totem identifying the reconnecting player
     * @param gameId the id/name of the lobby game
     * @throws ConnectionException if the target lobby is not found or a callback is missing
     */
    @Override
    public void reconnect(Totem totem, String gameId)
            throws ConnectionException {

        LobbyGame lobby = lobbyGameManager.getGameById(gameId);

        Callback currentCallback;

        synchronized (lock) {
            currentCallback = this.callback;
        }

        if (currentCallback == null) {
            throw new ConnectionException(
                    "Reconnection failed: missing RMI callback",
                    ConnectionErrorType.RECONNECTION_FAILED
            );
        }

        RMIConnection newConnection = new RMIConnection(currentCallback);

        /*
         * La LobbyGame:
         * - sostituisce la vecchia connessione RMI
         * - mette disconnected = false
         * - mette reconnectionPending = true
         * - NON riattiva subito il player nei broadcast
         */
        lobby.onPlayerReconnected(totem, newConnection);

        synchronized (lock) {
            this.totem = totem;
            this.lobbyGame = lobby;
        }

        System.out.println("[RMI RECONNECT] "
                + totem.getPlayerName()
                + " technically reconnected, waiting activation");
    }

    /**
     * Ensures that this handler is currently associated with a lobby; otherwise throws.
     *
     * @throws ConnectionException if not connected to a lobby
     */
    private void checkLobby() {
        if (lobbyGame == null) {
            throw new ConnectionException(
                    "Not connected to lobby",
                    ConnectionErrorType.PLAYER_NOT_IN_GAME
            );
        }
    }

    /**
     * Returns whether this handler currently represents a ready player (has totem and lobby).
     *
     * @return true if player is ready/connected, false otherwise
     */
    private boolean isPlayerReady() {
        synchronized (lock) {
            return totem != null && lobbyGame != null;
        }
    }

    /**
     * Ensures the handler is not already associated with a player; otherwise throws.
     *
     * @throws ConnectionException if already connected as a player
     */
    private void ensureNotConnected() {
        if (totem != null) {
            throw new ConnectionException(
                    "Already connected",
                    ConnectionErrorType.PLAYER_ALREADY_CONNECTED
            );
        }
    }


    /**
     * Accepts a successful connection by setting the server-side totem and callback.
     *
     * @param totem the assigned totem for the player
     * @param callback the RMI callback for notifications
     */
    public void acceptConnection(Totem totem, Callback callback) {
        synchronized (lock) {
            this.totem = totem;
            this.callback = callback;
        }
    }

    /**
     * Accepts a lobby selection and replies to the client with the current lobby players.
     *
     * @param lobbyGame the selected {@link LobbyGame}
     */
    public void acceptLobby(LobbyGame lobbyGame) {
        synchronized (lock) {
            this.lobbyGame = lobbyGame;
        }

        safeCallback(() ->
                callback.onSelectedLobby(lobbyGame.getPlayers())
        );
    }

    /**
     * Returns the current callback associated with this handler (thread-safe).
     *
     * @return the {@link Callback} or {@code null} if none
     */
    public Callback getCallback() {
        synchronized (lock) {
            return callback;
        }
    }

    /**
     * Requests quitting from the current game. If successful, schedules a {@link PlayerDisconnected}
     * event and notifies the client via {@link Callback#onQuitGame()}.
     *
     * @throws ConnectionException if the handler is not associated with a lobby
     */
    @Override
    public void quitFromGame() throws ConnectionException {
        if(lobbyGame == null){
            throw  new ConnectionException("Quit invalid command", ConnectionErrorType.QUIT_INVALID);
        }

        if (totem != null) {
            lobbyGame.onPlayerDisconnected(totem);
        }

        lobbyGame = null;
        totem = null;
        safeCallback(() ->
                callback.onQuitGame()
        );
    }

    /**
     * Retrieves the leaderboard scoring from the database and delivers it to the client
     * through the provided callback. The method establishes a database connection,
     * queries the top ranked players up to the specified limit, and safely invokes
     * the callback with the retrieved results.
     *
     * <p>If an error occurs during the database connection or query execution,
     * a connection error is handled internally.</p>
     *
     * @param numOfPlayer the maximum number of top-ranked players to retrieve;
     *                    if null or invalid, the underlying DAO behavior applies
     * @param callbackDB the callback used to return the leaderboard results to the client;
     *                   its {@code onScoringDatabase(List<GameResultEntry>)} method
     *                   will be invoked with the retrieved data
     *
     * @throws ConnectionException if a database connection failure occurs
     */

    public void handleDBScoring(Integer numOfPlayer, Callback callbackDB){
        GameResultDAO gameResultDAO;
        try{
            Connection connection = DBManager.getInstance().getConnection();
            gameResultDAO = new GameResultDAO(connection);
            List<GameResultEntry> gameResultEntries = gameResultDAO.getLeaderboard(numOfPlayer);
            safeCallback(() -> callbackDB.onScoringDatabase(gameResultEntries));
        } catch (Exception e) {
            handleConnectionError(new ConnectionException("DB connection failed", ConnectionErrorType.DB_CONNECTION_FAILURE));
        }
    }

    /**
     * Sends a connection-related error to the client's callback in a safe manner.
     *
     * @param e the connection exception to forward to the client
     */
    private void handleConnectionError(ConnectionException e) {
        safeCallback(() -> callback.onError(e));
    }
}