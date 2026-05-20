package it.polimi.ingsw.am38.network.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

public class SocketServer {

    private final int port;
    private final ExecutorService pool;
    private final LobbyGameManager lobbyGameManager;

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public SocketServer(int port, ExecutorService socketPool, LobbyGameManager lobbyGameManager) {
        this.port = port;
        this.pool = socketPool;
        this.lobbyGameManager = lobbyGameManager;
    }

    public void start() {
        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;

            while (running) {
                try {
                    Socket socket = ss.accept();

                    // ✅ PASSO MANAGER
                    SocketClientHandler handler = new SocketClientHandler(socket, lobbyGameManager);

                    pool.submit(handler);

                } catch (Exception clientEx) {
                    if (running) {
                        clientEx.printStackTrace();
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.shutdownNow();
        }
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (Exception ignored) {
        }
        pool.shutdownNow();
    }
}
