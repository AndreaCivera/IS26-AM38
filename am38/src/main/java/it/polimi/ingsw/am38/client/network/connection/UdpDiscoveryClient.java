package it.polimi.ingsw.am38.client.network.connection;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;

/**
 * Utility class that performs a simple UDP broadcast-based discovery of a
 * running game server on the local network.
 *
 * <p>The discovery mechanism sends a broadcast datagram containing the
 * literal "DISCOVER_SERVER" to port 8888 on all available network
 * interfaces and also to the global broadcast address. It then waits for a
 * reply and extracts the server IP address from the response.
 *
 * <p>Response format: the client expects a semicolon-separated response
 * where the second field (index 1) contains the server IP address. For
 * example: "GAMESERVER;192.168.1.10". If the response does not follow the
 * expected format an {@link IOException} is thrown.
 */

public class UdpDiscoveryClient {

    /**
     * Discover a server by broadcasting a discovery message and waiting for a
     * single response.
     *
     * @param timeoutMs maximum time to wait for a server response in
     *                  milliseconds
     * @return a {@link ServerInfo} containing the discovered server IP
     * @throws IOException if no response is received within the timeout or if
     *                     the response is malformed
     */
    public static ServerInfo discover(int timeoutMs) throws IOException {

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(timeoutMs);

            byte[] request = "DISCOVER_SERVER".getBytes();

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

            while (interfaces.hasMoreElements()) {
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
                        } catch (Exception ignored) {}
                    }
                }
            }

            // Receive single response
            byte[] buffer = new byte[256];
            DatagramPacket response = new DatagramPacket(buffer, buffer.length);

            try {
                socket.receive(response);
            } catch (SocketTimeoutException e) {
                throw new IOException("Server discovery timeout");
            }

            String received = new String(response.getData(), 0, response.getLength());
            String[] parts = received.split(";");

            if (parts.length < 2) {
                throw new IOException("Invalid response: " + received);
            }

            return new ServerInfo(parts[1]);
        }
    }
}