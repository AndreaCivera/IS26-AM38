package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.server.rmi.IRmiFactory;
import it.polimi.ingsw.am38.network.server.rmi.RmiClientHandler;
import it.polimi.ingsw.am38.network.server.rmi.RmiFactory;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.io.IOException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Server bootstrap utility responsible for starting server subsystems.
 *
 * <p>This class provides static helper methods used to start the server:
 * - network discovery (UDP),
 * - socket server,
 * - RMI registry and RMI service binding.</p>
 *
 * <p>The {@link #start()} method reads configuration from {@code config.properties},
 * initializes the {@link LobbyGameManager}, starts the socket server and registers
 * the RMI service using the machine's local IP address.</p>
 */
public class ServerBootstrap {

    /**
     * Attempts to obtain the local host IP address by creating a UDP socket and
     * connecting to a well-known external address (Google DNS). This avoids returning
     * the loopback address on multi-homed hosts.
     *
     * @return the local host IP address as a string
     * @throws IOException if an I/O error occurs while creating or using the socket
     */
    public static String getLocalIp() throws IOException {
        try (java.net.DatagramSocket socket = new java.net.DatagramSocket()) {
            socket.connect(java.net.InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        }
    }

    /**
     * Starts the server components:
     * <ul>
     *   <li>UDP discovery thread</li>
     *   <li>Loads configuration</li>
     *   <li>Creates and starts {@link LobbyGameManager}</li>
     *   <li>Starts the socket server in a dedicated thread pool</li>
     *   <li>Creates the RMI registry, exports the {@code RmiClientHandler} and binds it</li>
     * </ul>
     *
     * <p>The method logs network, socket and RMI configuration to the console after successful start.</p>
     *
     * @throws Exception if any initialization step fails (I/O, RMI setup, configuration errors)
     */
    public static void start() throws Exception {

        // UDP discovery
        new Thread(new UdpDiscoveryServer(), "UDP-Discovery").start();

        // Config
        ConfigLoader config = new ConfigLoader("config.properties");

        LobbyGameManager lobbyGameManager = new LobbyGameManager();

        // Socket server
        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));

        SocketServer socketServer = new SocketServer(
                config.getInt("socket.server.port"),
                socketPool,
                lobbyGameManager
        );

        new Thread(socketServer::start, config.getString("socket.service.name")).start();

        // ================= RMI =================

        String localIp = getLocalIp();

        System.setProperty("java.rmi.server.hostname", localIp);
        System.setProperty("sun.rmi.transport.tcp.responseTimeout",
                config.getString("network.client.inactive"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        RmiFactory rmiFactory = new RmiFactory(lobbyGameManager);

// Esporto la factory sulla porta configurata: rmi.server.port = 6969
        RmiFactory factoryStub = (RmiFactory) UnicastRemoteObject.exportObject(
                rmiFactory,
                config.getInt("rmi.server.port")
        );

        Naming.rebind(
                "rmi://" + localIp + ":" +
                        config.getInt("rmi.registry.port") + "/" +
                        config.getString("rmi.service.name"),
                factoryStub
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