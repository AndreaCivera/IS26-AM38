package it.polimi.ingsw.am38.client.network.connection;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;

/**
 * Utility class used to discover a running game server on the local network.
 *
 * <p>The discovery mechanism sends a UDP broadcast datagram containing the
 * {@code "DISCOVER_SERVER"} message to port {@code 8888}. The message is sent both
 * to the global broadcast address and to the broadcast addresses of all available
 * non-loopback network interfaces.</p>
 *
 * <p>After sending the discovery messages, the client waits until timeout for a valid
 * response prefixed with {@code "MESOS_SERVER;"}, whose second field contains the
 * server IP address, for example:</p>
 *
 * <pre>
 * MESOS_SERVER;192.168.1.10;1099;RMIMesosGames
 * </pre>
 *
 * <p>If no valid response is received within the configured timeout, an
 * {@link IOException} is thrown.</p>
 */
public class UdpDiscoveryClient {

    /**
     * Discovers a server by broadcasting a discovery message and waiting for a valid response.
     *
     * <p>The returned {@link ServerInfo} contains the IP address extracted from the
     * second field of the discovery response.</p>
     *
     * @param timeoutMs the maximum time, in milliseconds, to wait for a server response
     * @return information about the discovered server
     * @throws IOException if no valid response is received within the timeout
     */
    public static ServerInfo discover(int timeoutMs) throws IOException {

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);

            byte[] request = "DISCOVER_SERVER".getBytes(StandardCharsets.UTF_8);

            try {
                DatagramPacket packet = new DatagramPacket(
                        request,
                        request.length,
                        InetAddress.getByName("255.255.255.255"),
                        8888
                );
                socket.send(packet);
            } catch (Exception e) {
                e.printStackTrace();
            }

            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();

                if (!ni.isUp() || ni.isLoopback()) continue;

                for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                    InetAddress broadcast = ia.getBroadcast();

                    if (broadcast != null) {
                        try {
                            DatagramPacket packet = new DatagramPacket(
                                    request,
                                    request.length,
                                    broadcast,
                                    8888
                            );
                            socket.send(packet);
                        } catch (Exception ignored) {
                        }
                    }
                }
            }

            long deadline = System.currentTimeMillis() + Math.max(1, timeoutMs);
            byte[] buffer = new byte[256];

            while (true) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    throw new IOException("Server discovery timeout");
                }
                socket.setSoTimeout((int) Math.min(remaining, Integer.MAX_VALUE));

                DatagramPacket response = new DatagramPacket(buffer, buffer.length);
                try {
                    socket.receive(response);
                } catch (SocketTimeoutException e) {
                    throw new IOException("Server discovery timeout", e);
                }

                String received = new String(
                        response.getData(),
                        0,
                        response.getLength(),
                        StandardCharsets.UTF_8
                ).trim();
                String[] parts = received.split(";");

                if (parts.length >= 2 && "MESOS_SERVER".equals(parts[0]) && !parts[1].isBlank()) {
                    return new ServerInfo(parts[1].trim());
                }
            }
        }
    }
}