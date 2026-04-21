package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.network.send.IClientSender;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.ServerUpdateMapper;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;

public class TcpClientSender implements IClientSender {

    private final Socket socket;
    private final PrintWriter out;

    public TcpClientSender(Socket socket, PrintWriter out) {
        this.socket = Objects.requireNonNull(socket);
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public synchronized void send(ServerMessage message) throws Exception {
        if (!isAlive()) {
            throw new IllegalStateException("TCP channel is closed");
        }

        String json = ServerUpdateMapper.convertServerMessage(message);
        out.println(json);
        out.flush();

        if (out.checkError()) {
            throw new IllegalStateException("TCP send failed: writer is in error state");
        }
    }

    @Override
    public synchronized void close() {
        try {
            out.close();
        } catch (Exception ignored) { }

        try {
            socket.close();
        } catch (Exception ignored) { }
    }

    @Override
    public boolean isAlive() {
        return socket.isConnected() && !socket.isClosed() && !socket.isOutputShutdown();
    }
}
