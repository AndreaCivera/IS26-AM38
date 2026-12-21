package it.polimi.ingsw.am38.client.network.rmi;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * RMI-based implementation of {@link IConnectionToServer}.
 *
 * <p>This class adapts client-side requests to remote calls on a {@link ClientToServer}
 * server stub. It also keeps a reference to the client {@link Callback}, which is used
 * both for server notifications and for reporting local connection or application
 * errors to the client update pipeline.</p>
 *
 * <p>Remote transport failures are treated as connection losses and mark this handler
 * as disconnected. Application-level {@link ConnectionException}s are forwarded to the
 * callback without closing the connection.</p>
 */
public class RMIConnectionHandler implements IConnectionToServer {

    private final ClientToServer server;
    private final Callback clientCallback;
    private final AtomicBoolean connected = new AtomicBoolean(true);

    /**
     * Creates a new RMI connection handler.
     *
     * @param server the remote server stub used to send client requests
     * @param clientCallback the client callback used to receive server updates
     * @throws IllegalArgumentException if {@code server} or {@code clientCallback} is {@code null}
     */
    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) {
        if (server == null) {
            throw new IllegalArgumentException("server cannot be null");
        }
        if (clientCallback == null) {
            throw new IllegalArgumentException("clientCallback cannot be null");
        }

        this.server = server;
        this.clientCallback = clientCallback;
    }

    /**
     * Represents a remote operation that may return a value and may fail because of
     * RMI transport errors or application-level connection errors.
     *
     * @param <T> the return type of the remote operation
     */
    @FunctionalInterface
    private interface RemoteCall<T> {

        /**
         * Executes the remote operation.
         *
         * @return the result of the operation
         * @throws RemoteException if the RMI transport call fails
         * @throws ConnectionException if the server reports an application-level connection error
         */
        T call() throws RemoteException, ConnectionException;
    }

    /**
     * Verifies that this handler is still marked as connected.
     *
     * @throws RemoteException if the connection has already been closed
     */
    private void ensureConnected() throws RemoteException {
        if (!connected.get()) {
            throw new RemoteException("RMI connection already closed");
        }
    }

    /**
     * Executes a remote operation while preserving the distinction between transport
     * failures and application-level errors.
     *
     * <p>If a {@link RemoteException} occurs, the connection is marked as lost and the
     * exception is propagated. If a {@link ConnectionException} occurs, it is propagated
     * without closing the connection.</p>
     *
     * @param action the remote operation to execute
     * @param <T> the return type of the remote operation
     * @return the result returned by the remote operation
     * @throws RemoteException if an RMI transport failure occurs
     * @throws ConnectionException if the remote server reports a connection-related application error
     */
    private <T> T execute(RemoteCall<T> action) throws RemoteException, ConnectionException {
        ensureConnected();

        try {
            return action.call();
        } catch (RemoteException e) {
            handleRemoteDisconnection(e);
            throw e;
        }
    }

    /**
     * Executes a remote operation that does not return a meaningful value.
     *
     * @param action the remote operation to execute
     * @throws RemoteException if an RMI transport failure occurs
     * @throws ConnectionException if the remote server reports a connection-related application error
     */
    private void executeVoid(RemoteCall<Void> action) throws RemoteException, ConnectionException {
        execute(action);
    }

    /**
     * Handles an RMI transport disconnection.
     *
     * <p>The connection is marked as closed only once, even if multiple concurrent
     * operations fail. The client callback is notified about the RMI connection error
     * when possible.</p>
     *
     * @param e the remote exception that caused the disconnection
     */
    private void handleRemoteDisconnection(RemoteException e) {
        if (!connected.compareAndSet(true, false)) {
            return;
        }

        try {
            clientCallback.onRmiConnectionError();
        } catch (RemoteException ignored) {
        }

        System.err.println("RMI Connection lost! " + e.getMessage());
    }

    /**
     * Handles exceptions thrown by public API methods.
     *
     * <p>Remote exceptions are treated as transport failures. Connection exceptions
     * are treated as application-level errors and are forwarded to the client callback.</p>
     *
     * @param e the exception to handle
     */
    private void handleException(Exception e) {
        if (e instanceof RemoteException remoteException) {
            handleRemoteDisconnection(remoteException);
            return;
        }

        if (e instanceof ConnectionException connectionException) {
            notifyApplicationError(connectionException);
        }
    }

    /**
     * Sends an application-level connection error to the client callback.
     *
     * @param e the connection exception to report to the client
     */
    private void notifyApplicationError(ConnectionException e) {
        try {
            clientCallback.onError(e);
        } catch (RemoteException remoteException) {
            handleRemoteDisconnection(remoteException);
        }
    }

    /**
     * Requests the addition of a player to the selected lobby.
     *
     * @param color the color chosen by the player
     * @param playerName the name chosen by the player
     */
    @Override
    public void addPlayer(ColorType color, String playerName) {
        try {
            executeVoid(() -> {
                server.addPlayer(color, playerName);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Requests the list of available game lobbies from the server.
     *
     * <p>The received list is forwarded to the client callback as a game-parameters update.</p>
     */
    @Override
    public void showGames() {
        try {
            List<GameParameters> games = execute(server::getGames);
            clientCallback.onSendGameParameters(games);
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Selects the lobby game identified by the specified name.
     *
     * @param gameName the name of the lobby game to select
     */
    @Override
    public void selectLobbyGame(String gameName) {
        try {
            executeVoid(() -> {
                server.selectLobbyGame(gameName, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Notifies the server that the player is ready to play.
     */
    @Override
    public void readyToPlay() {
        try {
            executeVoid(() -> {
                server.readyToPlay();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Sends the selected player position to the server.
     *
     * @param position the selected position
     */
    @Override
    public void setPosition(Integer position) {
        try {
            executeVoid(() -> {
                server.setPosition(position);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Sends the cards chosen by the player to the server.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuilding the selected building cards
     */
    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
        try {
            executeVoid(() -> {
                server.chooseCard(selectedCharacters, selectedBuilding);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Sends a ping request to the server.
     *
     * @throws PingException if the RMI connection is lost while sending the ping
     */
    @Override
    public void ping() throws PingException {
        try {
            ensureConnected();
            server.ping();
        } catch (RemoteException e) {
            handleRemoteDisconnection(e);
            throw new PingException("RMI connection lost");
        }
    }

    /**
     * Requests the creation of a new game lobby on the server.
     *
     * @param gameParameters the parameters of the lobby to create
     */
    @Override
    public void addNewGameLobby(GameParameters gameParameters) {
        try {
            executeVoid(() -> {
                server.addNewGameLobby(gameParameters);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Requests reconnection to a game.
     *
     * @param totem the totem identifying the reconnecting player
     * @param gameId the identifier of the game lobby
     */
    @Override
    public void reconnect(Totem totem, String gameId) {
        try {
            executeVoid(() -> {
                server.reconnect(totem, gameId, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Requests the list of players currently present in the selected lobby.
     */
    @Override
    public void showPlayersInLobby() {
        try {
            executeVoid(() -> {
                server.showPlayerInLobby();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Requests disconnection from the current game or lobby.
     */
    @Override
    public void disconnectFromPlay() {
        try {
            executeVoid(() -> {
                server.quitFromGame();
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Requests leaderboard results from the server.
     *
     * @param numOfPlayer the maximum number of leaderboard entries to retrieve
     */
    @Override
    public void showLeaderBoard(Integer numOfPlayer) {
        try {
            executeVoid(() -> {
                server.handleDBScoring(numOfPlayer, clientCallback);
                return null;
            });
        } catch (Exception e) {
            handleException(e);
        }
    }

    /**
     * Indicates whether this handler is currently marked as connected.
     *
     * @return {@code true} if the RMI connection is considered active,
     *         {@code false} otherwise
     */
    public boolean isConnected() {
        return connected.get();
    }
}