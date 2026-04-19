package it.polimi.ingsw.am38.network.socket.client;

import it.polimi.ingsw.am38.network.api.IVirtualServer;

import java.io.ObjectInputStream;
import java.net.Socket;

public class SocketVirtualServerProxy  implements IVirtualServer {
    private Socket socket;
    private ObjectInputStream inputStream;

    @Override
    public void sendMessage(String msg) {

    }
}
