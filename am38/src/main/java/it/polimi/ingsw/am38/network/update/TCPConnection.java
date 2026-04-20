package it.polimi.ingsw.am38.network.update;

import java.io.PrintWriter;
import java.net.Socket;

public class TCPConnection implements IConnection {
    private final Socket socket;
    private final PrintWriter out;

    public TCPConnection(Socket socket, PrintWriter out) {
        this.socket = socket;
        this.out = out;
    }

    @Override
    public void send(String message) {
        out.println(message);
    }

    @Override
    public void close() {
        try {
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
