package it.polimi.ingsw.am38.network.socket.client;

import it.polimi.ingsw.am38.network.api.IVirtualServer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;

public class SocketVirtualServerProxy  implements IVirtualServer {
    private Socket socket;
    private BufferedWriter out;

    @Override
    public synchronized void sendMessage(String json) {
        try {
            out.write(json);
            out.newLine();
            out.flush();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
