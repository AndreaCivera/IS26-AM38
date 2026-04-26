package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.api.ServerNetwork;
import it.polimi.ingsw.am38.network.client.ClientMessageHandler;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerBootstrap {

    public static void main(String[] args) {
        try {
            new ServerBootstrap().start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void start() throws Exception {

        // Carico config
        ConfigLoader config = new ConfigLoader("config.properties");

        // Componenti condivisi
        SessionManager sessionManager = new SessionManager();
        ClientMessageHandler messageHandler = new ClientMessageHandler();

        // Socket server

        ExecutorService socketPool =
                Executors.newFixedThreadPool(
                        config.getInt("network.max.clients")
                );

        SocketServer socketServer = new SocketServer(
                config.getInt("socket.server.port"),
                sessionManager,
                messageHandler,
                socketPool
        );

        new Thread(socketServer::start, "SocketServer-Thread").start();

        //RMI Server
        System.setProperty("rmi.server.hostname", config.getString("rmi.server.hostname"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        ServerNetwork rmiServer = new RMIServer();

        String rmiUrl = "rmi://"
                + config.getString("rmi.server.hostname")
                + ":"
                + config.getInt("rmi.registry.port")
                + "/"
                + config.getString("rmi.service.name");

        Naming.rebind(rmiUrl, rmiServer);

        System.out.println("RMI bound su: " + rmiUrl);

        System.out.println("RMI Server avviato");
    }
}