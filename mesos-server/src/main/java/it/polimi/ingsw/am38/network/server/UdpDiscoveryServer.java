package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 * UDP discovery server used by clients to locate the game server on the network.
 *
 * <p>The server listens on UDP port {@code 8888} (or the configured discovery port)
 * and waits for discovery packets whose payload is equal to {@code "DISCOVER_SERVER"}.
 * When a valid request is received, it replies with the server information required
 * by clients to connect to the service.</p>
 *
 * <p>The response is a semicolon-separated string with the following format:</p>
 *
 * <pre>
 * MESOS_SERVER;&lt;local-ip&gt;;&lt;rmi-registry-port&gt;;&lt;rmi-service-name&gt;
 * </pre>
 */
public class UdpDiscoveryServer implements Runnable {

    private static final int DEFAULT_DISCOVERY_PORT = 8888;
    private static final int DEFAULT_RMI_REGISTRY_PORT = 1099;
    private static final String DEFAULT_RMI_SERVICE_NAME = "RMIMesosGames";

    private final int discoveryPort;
    private final int rmiRegistryPort;
    private final String rmiServiceName;

    /**
     * Creates a UDP discovery server loading RMI settings from {@code config.properties},
     * falling back to default values if configuration cannot be read.
     */
    public UdpDiscoveryServer() {
        this(loadConfigOrNull());
    }

    /**
     * Creates a UDP discovery server using the provided configuration loader.
     *
     * @param config the configuration loader, or {@code null} to use defaults
     */
    public UdpDiscoveryServer(ConfigLoader config) {
        int port = DEFAULT_DISCOVERY_PORT;
        int rmiPort = DEFAULT_RMI_REGISTRY_PORT;
        String serviceName = DEFAULT_RMI_SERVICE_NAME;

        if (config != null) {
            String configuredDiscoveryPort = config.getString("udp.discovery.port");
            if (configuredDiscoveryPort != null && !configuredDiscoveryPort.isBlank()) {
                try {
                    port = Integer.parseInt(configuredDiscoveryPort.trim());
                } catch (NumberFormatException ignored) {
                }
            }
            try {
                rmiPort = config.getInt("rmi.registry.port");
            } catch (Exception ignored) {
            }
            String configuredService = config.getString("rmi.service.name");
            if (configuredService != null && !configuredService.isBlank()) {
                serviceName = configuredService.trim();
            }
        }

        this.discoveryPort = port;
        this.rmiRegistryPort = rmiPort;
        this.rmiServiceName = serviceName;
    }

    private static ConfigLoader loadConfigOrNull() {
        try {
            return new ConfigLoader("config.properties");
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Starts the UDP discovery loop.
     *
     * <p>The method binds a {@link DatagramSocket} to the discovery port and waits
     * for incoming datagram packets until interrupted. Errors while processing
     * individual packets are logged without terminating the discovery loop.</p>
     */
    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(discoveryPort)) {
            byte[] buffer = new byte[256];

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                    socket.receive(request);

                    String message = new String(
                            request.getData(),
                            0,
                            request.getLength(),
                            StandardCharsets.UTF_8
                    ).trim();

                    if (!"DISCOVER_SERVER".equals(message)) {
                        continue;
                    }

                    String ip = ServerBootstrap.getLocalIp();
                    String response = "MESOS_SERVER;" + ip + ";" + rmiRegistryPort + ";" + rmiServiceName;

                    byte[] data = response.getBytes(StandardCharsets.UTF_8);

                    DatagramPacket reply = new DatagramPacket(
                            data,
                            data.length,
                            request.getAddress(),
                            request.getPort()
                    );

                    socket.send(reply);
                } catch (Exception packetEx) {
                    if (Thread.currentThread().isInterrupted()) {
                        break;
                    }
                    System.err.println("UDP discovery packet error: " + packetEx.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("UDP discovery server error: " + e.getMessage());
        }
    }
}