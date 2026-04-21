package it.polimi.ingsw.am38.network.request.tcp;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.message.ClientNetworkMessage;
import it.polimi.ingsw.am38.network.request.ClientMessageHandler;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class TcpClientHandler implements Runnable {
    private final BufferedReader in;
    private final ClientMessageHandler handler;
    private final SessionManager sessionManager;

    public TcpClientHandler(Socket socket, ClientMessageHandler handler, SessionManager sessionManager) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.handler = handler;
        this.sessionManager = sessionManager;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                try {
                    ClientNetworkMessage clientNetworkMessage = ;
                }
                catch
                handler.handle(msg);
            }

        } catch (Exception e) {
            System.out.println("TCP client disconnesso");
        }
    }
}
