package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.handlemessage.ClientUpdateHandler;
import it.polimi.ingsw.am38.client.network.ping.HeartbeatManager;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.connection.ConnectionFactory;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages the runtime components of the client networking layer.
 *
 * <p>This class creates and coordinates the main client-side networking objects:
 * the connection to the server, the heartbeat manager and the update handler that
 * consumes server messages.</p>
 *
 * <p>The connection is created through {@link ConnectionFactory} using the protocol
 * specified in {@link ClientLaunchOptions}. Server messages are stored in a
 * {@link MessageServerQueue} and processed asynchronously by a {@link ClientUpdateHandler}.</p>
 */
public class ClientRuntime {
    private final IConnectionToServer connectionToServer;
    private final HeartbeatManager heartbeatManager;
    private final ClientUpdateHandler clientUpdateHandler;
    private final ExecutorService executorService;

    /**
     * Creates a new client runtime.
     *
     * <p>The constructor initializes the server message queue, creates the connection
     * to the server, initializes the heartbeat manager and prepares the update handler
     * executor.</p>
     *
     * @param options the launch options containing the selected connection protocol
     * @param configLoader the configuration loader used to read network settings
     * @param view the view notified by the client networking layer
     * @throws IOException if an I/O error occurs while initializing the runtime
     */
    public ClientRuntime(ClientLaunchOptions options, ConfigLoader configLoader, IView view) throws IOException {
        MessageServerQueue messageServerQueue = new MessageServerQueue();

        this.connectionToServer = ConnectionFactory.createConnection(
                options.connectionProtocol(),
                configLoader,
                messageServerQueue,
                view
        );

        this.heartbeatManager = new HeartbeatManager(
                connectionToServer,
                view,
                options.connectionProtocol()
        );
        this.clientUpdateHandler = new ClientUpdateHandler(messageServerQueue, view, heartbeatManager);
        this.executorService = Executors.newSingleThreadScheduledExecutor();
    }

    /**
     * Starts the client runtime.
     *
     * <p>The client update handler is submitted to the internal executor service,
     * allowing server messages to be processed asynchronously.</p>
     */
    public void start() {
        executorService.submit(clientUpdateHandler);
    }

    /**
     * Stops the client runtime.
     *
     * <p>The internal executor service is shut down and the heartbeat manager is
     * stopped.</p>
     */
    public void stop() {
        executorService.shutdown();
        heartbeatManager.stop();
    }

    /**
     * Returns the connection used to communicate with the server.
     *
     * @return the client-to-server connection
     */
    public IConnectionToServer getConnectionToServer() {
        return connectionToServer;
    }
}