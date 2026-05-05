package it.polimi.ingsw.am38.network.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;


public class SocketServer {

    private final int port;
    private final ExecutorService pool;
    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public SocketServer(int port, ExecutorService socketPool) throws IOException {
        this.port = port;
        this.pool = socketPool;
    }

    public void start() {
        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;
            System.out.println("Server Socket avviato sulla porta " + port);

            while (running) {
                try {
                    Socket socket = ss.accept();
                    SocketClientHandler handler = new SocketClientHandler(socket);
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
            //TODO
        }
        pool.shutdownNow();
    }
}