package it.polimi.ingsw.am38.network.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * UDP discovery server used by clients to locate the game server on the network.
 *
 * <p>The server listens on the fixed UDP port {@code 8888} and waits for discovery
 * packets whose payload is equal to {@code "DISCOVER_SERVER"}. When a valid request
 * is received, it replies with the server information required by clients to connect
 * to the RMI service.</p>
 *
 * <p>The response is a semicolon-separated string with the following format:</p>
 *
 * <pre>
 * MESOS_SERVER;&lt;local-ip&gt;;&lt;rmi-registry-port&gt;;&lt;rmi-service-name&gt;
 * </pre>
 *
 * <p>In the current implementation, the RMI registry port and service name included
 * in the response are fixed to {@code 1099} and {@code RMIMesosGames}.</p>
 */
public class UdpDiscoveryServer implements Runnable {

    /**
     * Starts the UDP discovery loop.
     *
     * <p>The method binds a {@link DatagramSocket} to port {@code 8888} and waits
     * indefinitely for incoming datagram packets. For each valid discovery request,
     * the server detects its local IP address through {@link ServerBootstrap#getLocalIp()},
     * builds the discovery response and sends it back to the requesting client.</p>
     *
     * <p>Any exception raised while receiving or sending packets is caught and printed
     * to the console.</p>
     */
    @Override
    public void run() {
        int port = 8888;
        try (DatagramSocket socket = new DatagramSocket(port)) {

            byte[] buffer = new byte[256];

            while (true) {
                DatagramPacket request = new DatagramPacket(buffer, buffer.length);
                socket.receive(request);

                String message = new String(request.getData(), 0, request.getLength());

                if (!message.equals("DISCOVER_SERVER")) continue;

                String ip = ServerBootstrap.getLocalIp();
                String response = "MESOS_SERVER;" + ip + ";1099;RMIMesosGames";

                byte[] data = response.getBytes();

                DatagramPacket reply = new DatagramPacket(
                        data,
                        data.length,
                        request.getAddress(),
                        request.getPort()
                );

                socket.send(reply);
            }

        } catch (Exception e) {
            System.err.println("UDP discovery server error: " + e.getMessage());
        }
    }
}