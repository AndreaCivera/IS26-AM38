package it.polimi.ingsw.am38.network.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * UDP discovery server that listens for discovery requests from clients and replies
 * with the server's RMI service information.
 *
 * <p>The server binds to a fixed discovery port (8888) and waits for datagrams whose
 * payload equals the string {@code "DISCOVER_SERVER"}. For each valid discovery request
 * it responds with a semicolon-separated message containing the server type, IP,
 * RMI registry port and service name in the following format:</p>
 *
 * <pre>
 * MESOS_SERVER;<local-ip>;<rmi-registry-port>;RMIMesosGames
 * </pre>
 *
 * <p>The implementation uses blocking I/O and runs in its own thread. Exceptions
 * are caught and printed to the console to avoid terminating the hosting thread silently.</p>
 */
public class UdpDiscoveryServer implements Runnable {

    /**
     * UDP port used for discovery requests.
     */
    private final int port = 8888;

    /**
     * Main loop: listens for discovery packets and replies with server information.
     */
    @Override
    public void run() {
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
            e.printStackTrace();
        }
    }
}