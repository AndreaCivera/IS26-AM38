package it.polimi.ingsw.am38;

import it.polimi.ingsw.am38.network.core.ConnectionRegistry;
import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;

public class Launcher {
    public static void main(String[] args) {
        int port = 12345;

        ConnectionRegistry registry = new ConnectionRegistry();
        // controller/applier già creati nel tuo setup
        ServerMessageDispatcher dispatcher = new ServerMessageDispatcher(); //TODO

        SocketServerBootstrap bootstrap =
                new SocketServerBootstrap(port, dispatcher, registry);

        bootstrap.start(); // blocca il thread principale in accept loop
    }
}
