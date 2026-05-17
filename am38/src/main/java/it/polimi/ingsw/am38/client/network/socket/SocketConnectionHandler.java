package it.polimi.ingsw.am38.client.network.socket;


import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.gamevent.ClientRequestMapper;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.List;


public class SocketConnectionHandler implements IConnectionToServer {
    private final Socket socket;
    private final BufferedWriter out;
    private final BufferedReader in;

    public SocketConnectionHandler(Socket socket, MessageServerQueue handler) {
        try {
            this.socket = socket;
            this.out = new BufferedWriter( new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            this.in = new BufferedReader( new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            Thread listener = new Thread(new SocketListener(in, handler));
            listener.start();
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
        } catch (Exception e) {
            throw new RuntimeException("Errore invio messaggio Socket", e);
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
        send(new ChooseCardMessage(selectedCharacters, selectedBuilding));
    }

    @Override
    public void ping() throws PingException {
        try{
            send(new Ping());
        } catch (RuntimeException e) {
            throw new PingException(e.getMessage());
        }
    }

    @Override
    public void addNewGameLobby(GameParameters gameParameters) throws ConnectionException {
        send(new AddNewGameLobbyMessage(gameParameters));
    }

    @Override
    public void reconnect(Totem totem, String gameId) throws ConnectionException, RemoteException {
        send(new ReconnectMessage(gameId, totem));
    }

    @Override
    public void showPlayersInLobby() throws ConnectionException, RemoteException {
        send(new ShowPlayerInLobbyMessage());
    }


}

