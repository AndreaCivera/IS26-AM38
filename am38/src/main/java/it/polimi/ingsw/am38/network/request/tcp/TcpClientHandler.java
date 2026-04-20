package it.polimi.ingsw.am38.network.request.tcp;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.request.ClientMessageHandler;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;

public class TcpClientHandler implements Runnable {
    private final BufferedReader in;
    private final ClientMessageHandler handler;
    Totem totem;

    public TcpClientHandler(Socket socket, ClientMessageHandler handler) throws Exception {
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.handler = handler;
    }

    @Override
    public void run() {
        try {
            String msg;

            while ((msg = in.readLine()) != null) {
                handler.handle(msg);
            }

        } catch (Exception e) {
            System.out.println("TCP client disconnesso");
        }
    }
}
