package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.io.IOException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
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

        // UDP discovery
        new Thread(new UdpDiscoveryServer(), "UDP-Discovery").start();

        // Config
        ConfigLoader config = new ConfigLoader("config.properties");

        // ✅ Lobby manager (NON STATICO)
        LobbyGameManager lobbyGameManager = new LobbyGameManager();

        // ✅ NON SERVE PIÙ QUESTO (le lobby partono già dentro il manager)
        // ExecutorService executor = Executors.newFixedThreadPool(config.getInt("game.nthread"));
        // for(LobbyGame lobbyGame: LobbyGameManager.getLobbies()){
        //     executor.submit(lobbyGame);
        // }

        // Socket server
        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));

        // ✅ PASSA IL MANAGER
        SocketServer socketServer = new SocketServer(
                config.getInt("socket.server.port"),
                socketPool,
                lobbyGameManager
        );

        new Thread(socketServer::start, config.getString("socket.service.name")).start();

        // ================= RMI =================

        String localIp = getLocalIp();

        System.setProperty("java.rmi.server.hostname", localIp);
        System.setProperty("sun.rmi.transport.tcp.responseTimeout", config.getString("network.client.inactive"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        // ✅ PASSA IL MANAGER ANCHE QUI
        RmiClientHandler rmiServer = new RmiClientHandler(lobbyGameManager);

        ClientToServer stub = (ClientToServer) UnicastRemoteObject.exportObject(
                rmiServer,
                config.getInt("rmi.server.port")
        );

        Naming.rebind(
                "rmi://" + localIp + ":" +
                        config.getInt("rmi.registry.port") + "/" +
                        config.getString("rmi.service.name"),
                stub
        );

        // LOG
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
        System.out.println(" - URL:              rmi://" + localIp + ":" +
                config.getInt("rmi.registry.port") + "/" +
                config.getString("rmi.service.name"));

        System.out.println("===============================================================");
    }
}