package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.api.IRmiFactory;
import it.polimi.ingsw.am38.network.server.rmi.RmiFactory;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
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
     * Returns a non-loopback local IPv4 address assigned to an active network interface.
     *
     * <p>The method scans the available network interfaces and returns the first IPv4
     * address found on an interface that is up, not loopback, and not virtual. This
     * approach does not require an active Internet connection and can retrieve the
     * local IP address even when the machine is connected only to a local network.</p>
     *
     * <p>If no suitable address is found, the loopback address is returned as a
     * fallback.</p>
     *
     * @return the detected local IPv4 address, or the loopback address if no suitable
     *         network interface address is available
     * @throws IOException if an error occurs while reading the network interfaces
     */
    private static final List<String> VIRTUAL_INTERFACE_KEYWORDS = List.of(
            "docker", "vethernet", "wsl", "vmware", "virtualbox", "vbox",
            "virtual", "tailscale", "zerotier", "hamachi", "hyper-v"
    );

    private static final List<String> VIRTUAL_INTERFACE_PREFIXES = List.of(
            "virbr", "br-", "tun", "tap", "utun"
    );

    private static boolean isLikelyVirtualInterface(NetworkInterface networkInterface) {
        if (networkInterface.isVirtual()) {
            return true;
        }
        String name = networkInterface.getName() != null
                ? networkInterface.getName().toLowerCase(Locale.ROOT)
                : "";
        String displayName = networkInterface.getDisplayName() != null
                ? networkInterface.getDisplayName().toLowerCase(Locale.ROOT)
                : "";

        for (String prefix : VIRTUAL_INTERFACE_PREFIXES) {
            if (name.startsWith(prefix)) {
                return true;
            }
        }
        for (String keyword : VIRTUAL_INTERFACE_KEYWORDS) {
            if (name.contains(keyword) || displayName.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a non-loopback local IPv4 address assigned to an active physical network interface.
     *
     * <p>The method scans the available network interfaces, skipping down, loopback, and
     * virtual adapters (such as Docker, WSL, Hyper-V, VPN, and VM bridges). Site-local
     * IPv4 addresses (LAN private ranges) are preferred; if none is found, the first
     * non-loopback IPv4 address is returned, falling back to the loopback address.</p>
     *
     * @return the detected local IPv4 address, or the loopback address if no suitable
     *         network interface address is available
     * @throws IOException if an error occurs while reading the network interfaces
     */
    public static String getLocalIp() throws IOException {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            if (interfaces == null) {
                return InetAddress.getLoopbackAddress().getHostAddress();
            }

            String fallbackNonLoopback = null;

            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();

                if (!networkInterface.isUp()
                        || networkInterface.isLoopback()
                        || isLikelyVirtualInterface(networkInterface)) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();

                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();

                    if (address instanceof Inet4Address && !address.isLoopbackAddress()) {
                        if (address.isSiteLocalAddress()) {
                            return address.getHostAddress();
                        }
                        if (fallbackNonLoopback == null) {
                            fallbackNonLoopback = address.getHostAddress();
                        }
                    }
                }
            }

            if (fallbackNonLoopback != null) {
                return fallbackNonLoopback;
            }

            return InetAddress.getLoopbackAddress().getHostAddress();

        } catch (SocketException e) {
            throw new IOException("Impossibile ottenere l'indirizzo IP locale", e);
        }
    }

    /**
     * Starts the server and initializes all required network services.
     *
     * <p>The startup procedure performs the following operations:</p>
     * <ul>
     *     <li>loads server configuration from {@code config.properties};</li>
     *     <li>creates the {@link LobbyGameManager};</li>
     *     <li>creates and starts the socket server using a fixed-size thread pool;</li>
     *     <li>detects the local physical LAN IPv4 address to expose RMI services;</li>
     *     <li>creates the RMI registry;</li>
     *     <li>exports a {@link RmiFactory} as an {@link IRmiFactory} remote stub;</li>
     *     <li>binds the exported RMI factory in the registry;</li>
     *     <li>starts the UDP discovery server in a dedicated daemon thread.</li>
     * </ul>
     *
     * <p>After successful initialization, the method prints the active socket and RMI
     * configuration to the console.</p>
     *
     * @throws Exception if any startup step fails, including configuration loading,
     *                   socket setup, IP detection or RMI initialization
     */
    public static void start() throws Exception {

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

        Thread udpDiscoveryThread = new Thread(new UdpDiscoveryServer(config), "UDP-Discovery");
        udpDiscoveryThread.setDaemon(true);
        udpDiscoveryThread.start();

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