package it.polimi.ingsw.am38.client.network;


import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.gamevent.ClientRequestMapper;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;


public class SocketConnectionHandler implements IConnectionToServer {
    private final Socket socket;
    private final BufferedWriter out;
    private final BufferedReader in;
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

    public SocketConnectionHandler(Socket socket, MessageServerQueue handler) {
        try {
            this.socket = socket;
            this.out = new BufferedWriter( new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            this.in = new BufferedReader( new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            Thread listener = new Thread(new SocketListener(in, handler));
            listener.start();
            this.lastSentTime = System.currentTimeMillis();
            startHeartbeatThread();
        } catch (Exception e) {
            throw new RuntimeException("Errore connessione Socket", e);
        }
    }

    private synchronized void send(ClientMessage message) {
        try {
            String json = ClientRequestMapper.convertClientRequest(message);
            out.write(json);
            out.newLine();
            out.flush();
            this.lastSentTime = System.currentTimeMillis();
        } catch (Exception e) {
            throw new RuntimeException("Errore invio messaggio Socket", e);
        }
    }

    @Override
    public List<GameParameters> getGames() throws RemoteException {
        return List.of();
    }

    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException {
        send(new SelectLobbyGameMessage(gameName));
    }

    @Override
    public void addPlayer(ColorType color, String name) throws ConnectionException {
        send(new AddPlayerMessage(color, name));
    }

    @Override
    public void readyToPlay() throws ConnectionException {
        send(new ReadyToPlayMessage());
    }

    @Override
    public void setPosition(Integer position) throws RemoteException {
        send(new SetPositionMessage(position));
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException {
        send(new ClientGameMessage(selectedCharacters, selectedBuilding));
    }

    @Override
    public void ping() {
        send(new Ping());
    }

    private void startHeartbeatThread() {
        heartbeatScheduler.scheduleAtFixedRate(() -> {

            long now = System.currentTimeMillis();
            long timeSinceLastMessage = now - lastSentTime;

            if (timeSinceLastMessage >= pingTimeout) {
                ping();
            }

        }, 1, 5, TimeUnit.SECONDS);
    }
}

