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
                messageServerQueue,
                view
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
