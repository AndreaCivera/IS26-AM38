package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.game.LobbyGame;

import java.io.IOException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerBootstrap {

    public static void start() throws Exception {

        try{
            ExecutorService executor = Executors.newFixedThreadPool(new ConfigLoader("config.properties").getInt("game.nthread"));
            for(LobbyGame lobbyGame: LobbyGameManager.getLobbies()){
                executor.submit(lobbyGame);
            }
        } catch (IOException e) {
            System.err.println(e);
            return;
        }
        // Carico config
        ConfigLoader config = new ConfigLoader("config.properties");

        // Salvo il timeout dei client
        long clientTimeout = config.getLong("network.client.timeout.ms");

        // Socket server
        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));
        SocketServer socketServer = new SocketServer(config.getInt("socket.server.port"),socketPool);
        new Thread(socketServer::start, "SocketServer-Thread").start();

        //RMI Server
        System.setProperty("rmi.server.hostname", config.getString("rmi.server.hostname"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        RmiClientHandler rmiServer = new RmiClientHandler();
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