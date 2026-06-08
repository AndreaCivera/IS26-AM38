package it.polimi.ingsw.am38.client.network.socket;


import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.gamevent.ClientRequestMapper;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.DTO.CardDTO;

import javax.swing.text.View;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class SocketConnectionHandler implements IConnectionToServer {
    private final Socket socket;
    private final BufferedWriter out;
    private final BufferedReader in;
    private final Thread listenerThread;

    private final Object lock = new Object();
    private volatile boolean closed = false;

    public SocketConnectionHandler(Socket socket, MessageServerQueue handler, IView view) {
        try {
            this.socket = socket;
            this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            this.listenerThread = new Thread(new SocketListener(in, handler, this, view), "SocketListener");
            this.listenerThread.setDaemon(true);
            this.listenerThread.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void send(ClientMessage message) {
        synchronized (lock) {
            if (closed || socket.isClosed()) {
                throw new RuntimeException("Connection already closed");
            }

            try {
                String json = ClientRequestMapper.convertClientRequest(message);
                out.write(json);
                out.newLine();
                out.flush();
            } catch (IOException e) {
                closed = true;
                throw new RuntimeException("Socket message sending error", e);
            } catch (Exception e) {
                throw new RuntimeException("Socket message sending error", e);
            }
        }
    }

    public void close() {
        synchronized (lock) {
            if (closed) {
                return;
            }
            closed = true;

            try {
                if (listenerThread != null && listenerThread.isAlive()) {
                    listenerThread.interrupt();
                }
            } catch (Exception ignored) {}

            try {
                if (out != null) {
                    out.close();
                }
            } catch (IOException ignored) {}

            try {
                if (in != null) {
                    in.close();
                }
            } catch (IOException ignored) {}

            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException ignored) {}
        }
    }

    @Override
    public void showGames() {
        send(new ShowGameLobbyMessage());
    }

    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException {
        send(new SelectLobbyGameMessage(gameName));
    }

    @Override
    public void addPlayer(ColorType color, String name) {
        send(new AddPlayerMessage(color, name));
    }

    @Override
    public void readyToPlay() throws ConnectionException {
        send(new ReadyToPlayMessage());
    }

    @Override
    public void setPosition(Integer position) {
        send(new SetPositionMessage(position));
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
        send(new ChooseCardMessage(selectedCharacters, selectedBuilding));
    }

    @Override
    public void ping() {
        try{
            send(new Ping());
        } catch (RuntimeException e) {
            throw new PingException(e.getMessage());
        }
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters) {
        send(new AddNewGameLobbyMessage(gameParameters));
    }

    @Override
    public void reconnect(Totem totem, String gameId) {
        send(new ReconnectMessage(gameId, totem));
    }

    @Override
    public void showPlayersInLobby() {
        send(new ShowPlayerInLobbyMessage());
    }

    @Override
    public void disconnectFromPlay() {
        if (closed || socket.isClosed()) {
            return;
        }
        try {
            send(new QuitFromGameMessage());
        } catch (RuntimeException ignored) {}
    }

    @Override
    public void showLeaderBoard(Integer numOfPlayer){
        send(new DBScoringMessage(numOfPlayer));
    }
}

