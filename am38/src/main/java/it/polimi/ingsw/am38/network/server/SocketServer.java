package it.polimi.ingsw.am38.network.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

/**
 * Simple TCP server that accepts client socket connections and dispatches each
 * accepted socket to a {@link SocketClientHandler} executed by a provided thread pool.
 *
 * <p>The server runs a blocking accept loop on the configured port until {@link #stop()}
 * is invoked. Accepted client sockets are wrapped by {@link SocketClientHandler} and
 * submitted to the supplied {@link ExecutorService} for handling.</p>
 *
 * <p>The class is intentionally lightweight and delegates client protocol handling
 * and lifecycle management to {@link SocketClientHandler} and {@link LobbyGameManager}.</p>
 */
public class SocketServer {

    private final int port;
    private final ExecutorService pool;
    private final LobbyGameManager lobbyGameManager;

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    /**
     * Constructs a SocketServer that listens on the given port and uses the provided
     * thread pool to handle accepted clients.
     *
     * @param port the TCP port to bind the server socket to
     * @param socketPool the executor service used to run {@link SocketClientHandler} instances
     * @param lobbyGameManager the manager used by client handlers to access game lobbies
     */
    public SocketServer(int port, ExecutorService socketPool, LobbyGameManager lobbyGameManager) {
        this.port = port;
        this.pool = socketPool;
        this.lobbyGameManager = lobbyGameManager;
    }

    /**
     * Starts the server accept loop. This method binds a {@link ServerSocket} to the
     * configured port and repeatedly accepts incoming connections. For each accepted
     * socket a new {@link SocketClientHandler} is created and submitted to the pool.
     *
     * <p>If the server is stopped via {@link #stop()}, the accept loop will exit and
     * the provided pool will be shut down.</p>
     */
    public void start() {
        try (ServerSocket ss = new ServerSocket(port)) {
            this.serverSocket = ss;

            while (running) {
                try {
                    Socket socket = ss.accept();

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

    /**
     * Stops the server: marks it as not running, closes the server socket (if open)
     * and requests immediate shutdown of the thread pool.
     *
     * <p>After calling this method the server's accept loop will terminate and the
     * executor service will be shutdown immediately.</p>
     */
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