package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.server.rmi.IRmiFactory;
import it.polimi.ingsw.am38.network.server.rmi.RmiFactory;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Provides bootstrap operations for starting the server components.
 *
 * <p>This class contains static utility methods used to initialize the main server
 * subsystems, including UDP discovery, socket communication, lobby management and
 * RMI service registration.</p>
 *
 * <p>The {@link #start()} method reads configuration values from
 * {@code config.properties}, creates the {@link LobbyGameManager}, starts the socket
 * server and registers the RMI factory service using the local IP address of the
 * machine.</p>
 */
public class ServerBootstrap {

    /**
     * Returns the local IP address used by the machine to reach an external network.
     *
     * <p>The method creates a UDP socket and connects it to a well-known external
     * address. This allows the operating system to select the network interface that
     * would be used for outbound traffic, avoiding the loopback address in common
     * multi-interface environments.</p>
     *
     * @return the detected local IP address
     * @throws IOException if an error occurs while creating or using the socket
     */
    public static String getLocalIp() throws IOException {
        try (java.net.DatagramSocket socket = new java.net.DatagramSocket()) {
            socket.connect(java.net.InetAddress.getByName("8.8.8.8"), 10002);
            return socket.getLocalAddress().getHostAddress();
        }
    }

    /**
     * Starts the server and initializes all required network services.
     *
     * <p>The startup procedure performs the following operations:</p>
     * <ul>
     *     <li>starts the UDP discovery server in a dedicated thread;</li>
     *     <li>loads server configuration from {@code config.properties};</li>
     *     <li>creates the {@link LobbyGameManager};</li>
     *     <li>creates and starts the socket server using a fixed-size thread pool;</li>
     *     <li>detects the local IP address to expose RMI services;</li>
     *     <li>creates the RMI registry;</li>
     *     <li>exports a {@link RmiFactory} as an {@link IRmiFactory} remote stub;</li>
     *     <li>binds the exported RMI factory in the registry.</li>
     * </ul>
     *
     * <p>After successful initialization, the method prints the active socket and RMI
     * configuration to the console.</p>
     *
     * @throws Exception if any startup step fails, including configuration loading,
     *                   socket setup, IP detection or RMI initialization
     */
    public static void start() throws Exception {

        new Thread(new UdpDiscoveryServer(), "UDP-Discovery").start();

        ConfigLoader config = new ConfigLoader("config.properties");

        LobbyGameManager lobbyGameManager = new LobbyGameManager();

        ExecutorService socketPool = Executors.newFixedThreadPool(config.getInt("network.max.clients"));

        SocketServer socketServer = new SocketServer(
                config.getInt("socket.server.port"),
                socketPool,
                lobbyGameManager
        );

        new Thread(socketServer::start, config.getString("socket.service.name")).start();

        String localIp = getLocalIp();

        System.setProperty("java.rmi.server.hostname", localIp);
        System.setProperty("sun.rmi.transport.tcp.responseTimeout",
                config.getString("network.client.inactive"));

        LocateRegistry.createRegistry(config.getInt("rmi.registry.port"));

        RmiFactory rmiFactory = new RmiFactory(lobbyGameManager);

        IRmiFactory factoryStub = (IRmiFactory) UnicastRemoteObject.exportObject(
                rmiFactory,
                config.getInt("rmi.server.port")
        );

        Naming.rebind(
                "rmi://" + localIp + ":" +
                        config.getInt("rmi.registry.port") + "/" +
                        config.getString("rmi.service.name"),
                factoryStub
        );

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