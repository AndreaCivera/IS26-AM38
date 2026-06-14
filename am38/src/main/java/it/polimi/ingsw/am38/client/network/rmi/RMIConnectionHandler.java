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

public class RMIConnectionHandler implements IConnectionToServer {

    private final ClientToServer server;
    private final Callback clientCallback;
    private final AtomicBoolean connected = new AtomicBoolean(true);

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

    @FunctionalInterface
    private interface RemoteCall<T> {
        T call() throws RemoteException, ConnectionException;
    }

    private void ensureConnected() throws RemoteException {
        if (!connected.get()) {
            throw new RemoteException("RMI connection already closed");
        }
    }

    /**
     * Executes a remote call.
     * - RemoteException => transport/network failure => marks connection as closed
     * - ConnectionException => application/domain error => DO NOT close connection
     */
    private <T> T execute(RemoteCall<T> action) throws RemoteException, ConnectionException {
        ensureConnected();

        try {
            return action.call();
        } catch (RemoteException e) {
            handleRemoteDisconnection(e);
            throw e;
        } catch (ConnectionException e) {
            throw e;
        }
    }

    private void executeVoid(RemoteCall<Void> action) throws RemoteException, ConnectionException {
        execute(action);
    }

    /**
     * Called only for real RMI/transport failures.
     * compareAndSet avoids duplicate notifications from concurrent threads
     * (e.g. heartbeat + user action failing nearly at the same time).
     */
    private void handleRemoteDisconnection(RemoteException e) {
        if (!connected.compareAndSet(true, false)) {
            return;
        }

        try {
            clientCallback.onRmiConnectionError();
        } catch (RemoteException ignored) {
            // Nothing else we can do here
        }

        System.err.println("RMI Connection lost! " + e.getMessage());
    }

    /**
     * Handles exceptions surfaced by public API methods.
     * - RemoteException => connection failure
     * - ConnectionException => semantic/application error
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

    private void notifyApplicationError(ConnectionException e) {
        try {
            clientCallback.onError(e);
        } catch (RemoteException remoteException) {
            handleRemoteDisconnection(remoteException);
        }
    }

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

    @Override
    public void showGames() {
        try {
            List<GameParameters> games = execute(server::getGames);
            clientCallback.onSendGameParameters(games);
        } catch (Exception e) {
            handleException(e);
        }
    }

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
     * Optional utility method if somewhere else in the client
     * you need to inspect connection state.
     */
    public boolean isConnected() {
        return connected.get();
    }
}