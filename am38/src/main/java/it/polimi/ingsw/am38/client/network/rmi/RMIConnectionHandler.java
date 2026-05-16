package it.polimi.ingsw.am38.client.network.rmi;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.network.game.GameParameters;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnectionHandler implements IConnectionToServer {

    private final ClientToServer server;
    private final Callback clientCallback;

    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) {
        this.server = server;
        this.clientCallback = clientCallback;
    }

    @FunctionalInterface
    private interface RemoteCall<T> {
        T call() throws RemoteException, ConnectionException;
    }

    private <T> T safeCall(RemoteCall<T> action) throws ConnectionException, RemoteException {
        try {
            return action.call();
        } catch (RemoteException e) {
            handleDisconnection(e);
            throw e;
        }
    }

    private void safeRun(RemoteCall<Void> action) throws ConnectionException, RemoteException {
        safeCall(action);
    }

    private void handleDisconnection(Exception e) {
        System.err.println("⚠ Connessione RMI persa");
        e.printStackTrace();

    }

    // =========================
    // IMPLEMENTATION
    // =========================

    @Override
    public void addPlayer(ColorType color, String playerName)
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.addPlayer(color, playerName);
            return null;
        });
    }

    @Override
    public void showGames() throws RemoteException {

        try {
            List<GameParameters> games = safeCall(server::getGames);
            clientCallback.onSendGameParameters(games);
        } catch (ConnectionException e) {
            // non dovrebbe succedere qui, ma lo proteggiamo
            handleDisconnection(e);
        }
    }

    @Override
    public void selectLobbyGame(String gameName)
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.selectLobbyGame(gameName, clientCallback);
            return null;
        });
    }

    @Override
    public void readyToPlay()
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.readyToPlay();
            return null;
        });
    }

    @Override
    public void setPosition(Integer position)
            throws RemoteException {

        try {
            safeRun(() -> {
                server.setPosition(position);
                return null;
            });
        } catch (ConnectionException ignored) {}
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters,
                           List<CardDTO> selectedBuilding)
            throws RemoteException {

        try {
            safeRun(() -> {
                server.chooseCard(selectedCharacters, selectedBuilding);
                return null;
            });
        } catch (ConnectionException ignored) {}
    }

    @Override
    public void ping() throws PingException {
        try {
            server.ping();
        } catch (RemoteException e) {
            handleDisconnection(e);
            throw new PingException("Connessione persa");
        }
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters)
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.addNewGameLobby(gameParameters);
            return null;
        });
    }

    @Override
    public void reconnect(Totem totem, String gameId)
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.reconnect(totem, gameId);
            return null;
        });
    }

    @Override
    public void showPlayersInLobby()
            throws ConnectionException, RemoteException {

        safeRun(() -> {
            server.showPlayerInLobby();
            return null;
        });
    }
}