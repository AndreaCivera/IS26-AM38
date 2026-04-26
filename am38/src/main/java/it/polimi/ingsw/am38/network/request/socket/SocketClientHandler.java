package it.polimi.ingsw.am38.network.request.socket;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.message.*;
import it.polimi.ingsw.am38.network.client.ClientMessageHandler;
import it.polimi.ingsw.am38.network.update.TCPConnection;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class SocketClientHandler implements Runnable {
    private final BufferedReader in;
    private final ClientMessageHandler handler;
    private final SessionManager sessionManager;
    private final ObjectMapper mapper = new ObjectMapper();
    private Socket socket;

    public SocketClientHandler(Socket socket, ClientMessageHandler handler, SessionManager sessionManager) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.handler = handler;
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
                        handler.handle(((ClientGameNetworkMessage) clientNetworkMessage).getJsonGameMessage());
                    }
                    if(clientNetworkMessage instanceof AddPlayerNetworkMessage){
                        ColorType colorType = ((AddPlayerNetworkMessage) clientNetworkMessage).getColor();
                        String playerName = ((AddPlayerNetworkMessage) clientNetworkMessage).getPlayerName();
                        if (!sessionManager.isAlreadyChosen(colorType, playerName)) {
                            sessionManager.addPlayer(new Totem(playerName, colorType), new TCPConnection(this.socket,new PrintWriter(socket.getOutputStream(), true)));
                        }
                        else{
                            PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
                            printWriter.println("You are already chosen");
                            socket.close();
                        }
                    }
                    if (clientNetworkMessage instanceof ReadyToPlayNetworkMessage){
                        Totem totem = ((ReadyToPlayNetworkMessage) clientNetworkMessage).getTotem();
                        PlayerState playerState = ((ReadyToPlayNetworkMessage) clientNetworkMessage).getPlayerState();
                        if (sessionManager.isConnected(totem)){
                            sessionManager.setState(totem,  playerState);
                        }
                        else {
                            socket.close();
                        }
                    }
                    if (clientNetworkMessage instanceof ClientGameNetworkMessage) {
                        handler.handle(msg);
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
