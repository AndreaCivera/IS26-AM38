package it.polimi.ingsw.am38.network.socket.server;

import it.polimi.ingsw.am38.network.core.ConnectionRegistry;
import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServerBootstrap {
    private Integer port;
    private ServerMessageDispatcher dispatcher;
    private ConnectionRegistry registry;

    private volatile boolean running = false;
    private ServerSocket serverSocket;
    private final ExecutorService pool = Executors.newCachedThreadPool();

    public SocketServerBootstrap(int port, ServerMessageDispatcher dispatcher, ConnectionRegistry registry) {
        this.port = port;
        this.dispatcher = dispatcher;
        this.registry = registry;
    }

    public void start() {
        running = true;
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("[SOCKET] Server in ascolto su porta " + port);

            while (running) {
                Socket socket = serverSocket.accept();
                SocketClientReader reader = getSocketClientReader(socket);
                pool.submit(reader);
            }
        } catch (IOException e) {
            if (running) {
                throw new RuntimeException("Errore SocketServerBootstrap.start()", e);
            }
        } finally {
            stop();
        }
    }

    private SocketClientReader getSocketClientReader(Socket socket) throws IOException {
        SocketClientConnection connection = new SocketClientConnection(socket);
        BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );

        SocketClientReader reader = new SocketClientReader(
                in,
                dispatcher,
                connection,
                registry
                // eventualmente playerTotem null finché non arriva SetConnection
        );
        return reader;
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}
        pool.shutdownNow();
    }
}
