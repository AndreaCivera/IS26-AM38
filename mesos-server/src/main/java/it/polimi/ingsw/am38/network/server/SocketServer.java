package it.polimi.ingsw.am38.network.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;

/**
 * TCP server responsible for accepting socket client connections.
 *
 * <p>This server listens on a configured TCP port and, for each accepted client
 * connection, creates a {@link SocketClientHandler}. Each handler is submitted to
 * the provided {@link ExecutorService}, which is responsible for executing the
 * client-handling logic.</p>
 *
 * <p>The server runs a blocking accept loop while it is marked as running. Client
 * protocol handling and lobby-related operations are delegated to
 * {@link SocketClientHandler} and {@link LobbyGameManager}.</p>
 */
public class SocketServer {

    private final int port;
    private final ExecutorService pool;
    private final LobbyGameManager lobbyGameManager;

    private volatile boolean running = true;
    private ServerSocket serverSocket;

    /**
     * Creates a new socket server.
     *
     * @param port the TCP port on which the server socket will listen
     * @param socketPool the executor service used to run client handlers
     * @param lobbyGameManager the lobby manager used by client handlers to access lobby games
     */
    public SocketServer(int port, ExecutorService socketPool, LobbyGameManager lobbyGameManager) {
        this.port = port;
        this.pool = socketPool;
        this.lobbyGameManager = lobbyGameManager;
    }

    /**
     * Starts the socket server accept loop.
     *
     * <p>The method creates a {@link ServerSocket} bound to the configured port and
     * repeatedly waits for incoming client connections. For each accepted socket, a
     * new {@link SocketClientHandler} is created and submitted to the executor service.</p>
     *
     * <p>If an exception occurs while accepting or handling a client connection, it is
     * printed only if the server is still running. When the accept loop terminates,
     * the executor service is shut down immediately.</p>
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
     * Stops the socket server.
     *
     * <p>The server is marked as no longer running, the server socket is closed if it
     * is currently open, and the executor service is requested to shut down immediately.
     * Closing the server socket causes the blocking accept operation in {@link #start()}
     * to terminate.</p>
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