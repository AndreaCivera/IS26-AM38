package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RMIConnectionHandler implements IConnectionToServer {
    private final ClientToServer server;
    Callback clientCallback;
    private volatile long lastSentTime;
    private static final long pingTimeout;
    static {
        try {
            pingTimeout = new ConfigLoader("config.properties").getLong("network.client.ping.timeout");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    private final ScheduledExecutorService heartbeatScheduler = Executors.newSingleThreadScheduledExecutor();

    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) {
        this.server = server;
        this.clientCallback = clientCallback;
        this.lastSentTime = System.currentTimeMillis();
        startHeartbeatThread();
    }

    @Override
    public void addPlayer(ColorType color, String playerName) throws ConnectionException, RemoteException {
        server.addPlayer(color, playerName, clientCallback);
        this.lastSentTime = System.currentTimeMillis();
    }

    private void handleError(Exception e) {
        System.err.println("Errore RMI");
        e.printStackTrace();
    }

    @Override
    public List<GameParameters> getGames() throws RemoteException {
        return List.of();
    }

    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException, RemoteException {
        server.selectLobbyGame(gameName, clientCallback);
    }

    @Override
    public void readyToPlay() throws ConnectionException, RemoteException {
        server.readyToPlay();
        this.lastSentTime = System.currentTimeMillis();
    }

    @Override
    public void setPosition(Integer position) throws RemoteException {
        server.setPosition(position);
        this.lastSentTime = System.currentTimeMillis();
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException {
        server.chooseCard(selectedCharacters, selectedBuilding);
        this.lastSentTime = System.currentTimeMillis();
    }

    @Override
    public void ping() throws RemoteException {
        try {
            server.ping();
            lastSentTime = System.currentTimeMillis();
        } catch (Exception e) {
            System.out.println("Server non raggiungibile (PING fallito)");
        }
    }

    private void startHeartbeatThread() {
        heartbeatScheduler.scheduleAtFixedRate(() -> {

            long now = System.currentTimeMillis();
            long timeSinceLastMessage = now - lastSentTime;

            if (timeSinceLastMessage >= pingTimeout) {
                try {
                    ping();
                } catch (RemoteException e) {
                    throw new RuntimeException(e);
                }
            }

        }, 1, 5, TimeUnit.SECONDS);
    }
}
