package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.network.core.IClientConnection;

import java.io.ObjectOutputStream;
import java.net.Socket;

public class SocketClientConnection implements IClientConnection {
    private Socket socket;
    private ObjectOutputStream objectOutputStream;

    @Override
    public void send(String msg) {

    }

    @Override
    public void close() {

    }
}
