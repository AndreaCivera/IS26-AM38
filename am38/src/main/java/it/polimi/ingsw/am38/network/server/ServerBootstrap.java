package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.request.MessageQueue;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerBootstrap {
    public static void start(MessageQueue messageQueue, SessionManager sessionManager) throws Exception {

        // Carico config
        ConfigLoader config = new ConfigLoader("config.properties");

        // Salvo il timeout dei client
        long clientTimeout = config.getLong("network.client.timeout.ms");

        // Socket server
        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));
        SocketServer socketServer = new SocketServer(config.getInt("socket.server.port"), sessionManager, messageQueue,socketPool);
        new Thread(socketServer::start, "SocketServer-Thread").start();

        //RMI Server
        System.setProperty("rmi.server.hostname", config.getString("rmi.server.hostname"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        RmiClientHandler rmiServer = new RmiClientHandler(sessionManager, messageQueue);
        String rmiUrl = "rmi://"
                + config.getString("rmi.server.hostname")
                + ":"
                + config.getInt("rmi.registry.port")
                + "/"
                + config.getString("rmi.service.name");

        Naming.rebind(rmiUrl, rmiServer);

        System.out.println("RMI Server avviato all'indirizzo " + rmiUrl + "\nLa porta successiva alla connessione è " + config.getInt("rmi.server.port"));
    }
}