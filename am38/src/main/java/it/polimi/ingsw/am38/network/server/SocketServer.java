package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.EventQueue;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SocketServer {

    private final int port;
    private final SessionManager sessionManager;
    private final EventQueue eventQueue;
    private final ExecutorService pool;

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    public SocketServer(int port, SessionManager sessionManager, EventQueue eventQueue, ExecutorService socketPool) throws IOException {
        this.port = port;
        this.sessionManager = sessionManager;
        this.eventQueue = eventQueue;
        this.pool = Executors.newCachedThreadPool();
    }

    public void start() {
        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;
            System.out.println("Server TCP avviato sulla porta " + port);

            while (running) {
                try {
                    Socket socket = ss.accept();
                    SocketClientHandler handler = new SocketClientHandler(socket, eventQueue, sessionManager);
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