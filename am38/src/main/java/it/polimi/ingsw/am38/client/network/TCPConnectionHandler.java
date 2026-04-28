package it.polimi.ingsw.am38.client.network;


import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.ClientRequestMapper;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.*;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;


public class TCPConnectionHandler implements IConnectionToServer {
    private final Socket socket;
    private final BufferedWriter out;
    private final BufferedReader in;

    public TCPConnectionHandler(Socket socket,
                                MessageServerQueue handler) {
        try {
            this.socket = socket;
            this.out = new BufferedWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)
            );


            this.in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
            );


            Thread listener =
                    new Thread(new SocketListener(in, handler));
            listener.start();

        } catch (Exception e) {
            throw new RuntimeException("Errore connessione TCP", e);
        }
    }

    @Override
    public void addPlayer(ColorType color, String playerName) {
        send(new AddPlayerRequest(color, playerName) {
        });
    }

    @Override
    public void readyToPlay(Totem totem) {
        send(new ReadyToPlayRequest(totem));
    }

    @Override
    public void setPosition(Integer position, Totem totem) {
        send(new SetPositionRequest(totem, position));
    }

    @Override
    public void chooseCard(List<CardId> cardIds,
                           Totem totem) {
        send(new ChooseCardRequest(totem, cardIds));
    }

    private synchronized void send(ClientGameMessage message) {
        try {
            String json = ClientRequestMapper.convertClientRequest(message);
            out.write(json);
            out.newLine();
            out.flush();
        } catch (Exception e) {
            throw new RuntimeException("Errore invio messaggio TCP", e);
        }
    }
}

