package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.network.core.IClientConnection;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class SocketClientConnection implements IClientConnection {
    private Socket socket;
    private BufferedWriter out;

    public SocketClientConnection(Socket socket) {
        this.socket = socket;
    }

    @Override
    public synchronized void send(String json) {
        try {
            out.write(json);
            out.newLine();
            out.flush();
        } catch (IOException e) { close(); }
    }

    @Override
    public void close() {

    }
}
