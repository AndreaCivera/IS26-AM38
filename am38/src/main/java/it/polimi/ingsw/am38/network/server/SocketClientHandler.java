package it.polimi.ingsw.am38.network.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class SocketClientHandler implements Runnable {
    private final BufferedReader in;
    private final MessageQueue messageQueue;
    private final SessionManager sessionManager;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Socket socket;
    private final PrintWriter out;

    public SocketClientHandler(Socket socket, MessageQueue messageQueue, SessionManager sessionManager) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.messageQueue = messageQueue;
        this.sessionManager = sessionManager;
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ClientNetworkMessage clientNetworkMessage = mapper.readValue(msg, ClientNetworkMessage.class);

                    if(clientNetworkMessage instanceof ClientGameNetworkMessage){
                        ClientGameMessage message = mapper.readValue(((ClientGameNetworkMessage) clientNetworkMessage).getJsonGameMessage(), ClientGameMessage.class);
                        messageQueue.enqueue(message);
                        //TODO capire come prendere il totem dal messaggio per segnare la connessione attiva
                        //sessionManager.getPlayerSession(message.getTotem()).markClientAlive();
                    }

                    if(clientNetworkMessage instanceof AddPlayerNetworkMessage){
                        ColorType colorType = ((AddPlayerNetworkMessage) clientNetworkMessage).getColor();
                        String playerName = ((AddPlayerNetworkMessage) clientNetworkMessage).getPlayerName();
                        if (!sessionManager.isAlreadyChosen(colorType, playerName)) {
                            Totem t = new Totem(playerName, colorType);
                            sessionManager.addPlayer(t,new PlayerSession(t, new TCPConnection(this.socket,new PrintWriter(socket.getOutputStream(), true))));
                            sessionManager.getPlayerSession(t).markClientAlive();
                        }
                        else{
                            out.println("You are already chosen");

                            socket.close();
                        }
                    }
                    if (clientNetworkMessage instanceof ReadyToPlayNetworkMessage){
                        Totem totem = ((ReadyToPlayNetworkMessage) clientNetworkMessage).getTotem();
                        PlayerState playerState = ((ReadyToPlayNetworkMessage) clientNetworkMessage).getPlayerState();
                        if (sessionManager.isConnected(totem)){
                            sessionManager.setState(totem,  playerState);
                            sessionManager.getPlayerSession(totem).markClientAlive();
                        }
                        else {
                            socket.close();
                        }
                    }
                    if (clientNetworkMessage instanceof Ping){
                        sessionManager.getPlayerSession(((Ping) clientNetworkMessage).getTotem()).markClientAlive();
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
