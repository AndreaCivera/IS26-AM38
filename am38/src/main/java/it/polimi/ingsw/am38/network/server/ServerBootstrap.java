package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.game.LobbyGame;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Enumeration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerBootstrap {

    public static String getLocalIp() throws IOException {
        try (java.net.DatagramSocket socket = new java.net.DatagramSocket()) {
            socket.connect(java.net.InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        }
    }

    public static void start() throws Exception {

        //THread che risponde con il proprio ip quando un clinet lo chiede in broadcast nella rete
        new Thread(new UdpDiscoveryServer(), "UDP-Discovery").start();

        // Carico config
        ConfigLoader config = new ConfigLoader("config.properties");

        ExecutorService executor = Executors.newFixedThreadPool(config.getInt("game.nthread"));
        for(LobbyGame lobbyGame: LobbyGameManager.getLobbies()){
            executor.submit(lobbyGame);
        }

        // Socket server
        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));
        SocketServer socketServer = new SocketServer(config.getInt("socket.server.port"),socketPool);
        new Thread(socketServer::start, config.getString("socket.service.name")).start();

        //RMI Server
        // IP automatico
        String localIp = getLocalIp();

        System.setProperty("java.rmi.server.hostname", localIp);
        System.setProperty("sun.rmi.transport.tcp.responseTimeout", config.getString("network.client.inactive"));

        // Registry
        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        // Creo il server
        RmiClientHandler rmiServer = new RmiClientHandler();

        ClientToServer stub = (ClientToServer) UnicastRemoteObject.exportObject(
                                rmiServer,
                                config.getInt("rmi.server.port")
        );

        // Binding SOLO nome → registry
        Naming.rebind(
                "rmi://" + localIp + ":" +
                        config.getInt("rmi.registry.port") + "/" +
                        config.getString("rmi.service.name"),
                stub
        );

        // Log chiaro
        System.out.println("===============================================================");
        System.out.println("        SERVER AVVIATO");
        System.out.println("===============================================================");

        System.out.println("[INFO] Rete:");
        System.out.println(" - IP Server:        " + localIp);

        System.out.println("\n[INFO] Socket:");
        System.out.println(" - Porta:            " + config.getInt("socket.server.port"));
        System.out.println(" - Service Name:     " + config.getString("socket.service.name"));

        System.out.println("\n[INFO] RMI:");
        System.out.println(" - Registry Port:    " + config.getInt("rmi.registry.port"));
        System.out.println(" - Server Port:      " + config.getInt("rmi.server.port"));
        System.out.println(" - Service Name:     " + config.getString("rmi.service.name"));
        System.out.println(" - URL:              rmi://" + localIp + ":" + config.getInt("rmi.registry.port") + "/" + config.getString("rmi.service.name"));

        System.out.println("===============================================================");
    }
}