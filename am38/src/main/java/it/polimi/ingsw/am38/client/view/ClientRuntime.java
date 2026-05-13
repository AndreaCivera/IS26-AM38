package it.polimi.ingsw.am38.client.view;

import it.polimi.ingsw.am38.client.ClientLaunchOptions;
import it.polimi.ingsw.am38.client.network.ClientUpdateHandler;
import it.polimi.ingsw.am38.client.network.HeartbeatManager;
import it.polimi.ingsw.am38.client.network.IView;
import it.polimi.ingsw.am38.client.network.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.connection.ConnectionFactory;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClientRuntime {
    private final IConnectionToServer connectionToServer;
    private final MessageServerQueue messageServerQueue;
    private final HeartbeatManager heartbeatManager;
    private final ClientUpdateHandler clientUpdateHandler;
    private final ExecutorService executorService;

    public ClientRuntime(
            ClientLaunchOptions options,
            ConfigLoader configLoader,
            IView view
    ) throws IOException {
        this.messageServerQueue = new MessageServerQueue();

        this.connectionToServer = ConnectionFactory.createConnection(
                options.connectionProtocol(),
                configLoader,
                messageServerQueue
        );

        this.heartbeatManager = new HeartbeatManager(connectionToServer, view);
        this.clientUpdateHandler = new ClientUpdateHandler(messageServerQueue, view, heartbeatManager);
        this.executorService = Executors.newSingleThreadScheduledExecutor();
    }

    public void start(){
        executorService.submit(clientUpdateHandler);
    }

    public void stop(){
        executorService.shutdown();
        heartbeatManager.stop();
    }

    public IConnectionToServer getConnectionToServer() {
        return connectionToServer;
    }

}
