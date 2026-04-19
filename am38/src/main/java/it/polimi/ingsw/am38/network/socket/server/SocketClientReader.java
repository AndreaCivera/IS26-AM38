package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;

import java.io.ObjectInputStream;

public class SocketClientReader implements Runnable {
    private ObjectInputStream inputStream;
    private ServerMessageDispatcher dispatcher;
    private SocketClientConnection connection;

    @Override
    public void run() {

    }
}
