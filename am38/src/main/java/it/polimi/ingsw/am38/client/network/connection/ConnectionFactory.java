package it.polimi.ingsw.am38.client.network.connection;

import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.rmi.RMIConnectionHandler;
import it.polimi.ingsw.am38.client.network.socket.SocketConnectionHandler;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.rmi.CallBackHandler;
import it.polimi.ingsw.am38.network.server.rmi.IRmiFactory;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.io.IOException;
import java.net.Socket;
import java.rmi.Naming;

/**
 * Factory that creates client-side connections to a game server using the
 * specified protocol. The factory encapsulates the logic to discover a
 * server on the local network (via {@link UdpDiscoveryClient}) and to
 * instantiate the appropriate connection handler (RMI or socket-based).
 *
 * <p>The public API exposes a single convenience method {@link #createConnection}
 * which tries discovered hosts and common localhost addresses in order.
 */
public class ConnectionFactory {

    /**
     * Create a connection to a server using the provided protocol.
     *
     * @param protocol the transport protocol to use (RMI or SOCKET)
     * @param config a configuration loader providing ports, timeouts and
     *               service names
     * @param messageServerQueue queue used to deliver messages coming from
     *                           the server back to the client
     * @return an implementation of {@link IConnectionToServer}
     * @throws IllegalArgumentException if an unsupported protocol is passed
     * @throws FailedConnectionError if the factory cannot establish a connection
     *         using the requested protocol
     */
    public static IConnectionToServer createConnection(
            ConnectionProtocol protocol,
            ConfigLoader config,
            MessageServerQueue messageServerQueue,
            IView view
    ) {
        return switch (protocol) {
            case RMI -> createRMI(config, messageServerQueue);
            case SOCKET -> createSocket(config, messageServerQueue, view);
            default -> throw new IllegalArgumentException("Protocol not supported");
        };
    }

    /**
     * Attempt to create an RMI-based connection.
     *
     * <p>The method first looks up the remote RMI factory, then requests a
     * dedicated {@link ClientToServer} handler for this specific client.
     * The callback is still created client-side and passed later using
     * the existing architecture.</p>
     *
     * @throws FailedConnectionError when no reachable RMI service is found
     */
    private static IConnectionToServer createRMI(
            ConfigLoader config,
            MessageServerQueue messageServerQueue
    ) throws FailedConnectionError {

        int port = config.getInt("rmi.registry.port");
        String service = config.getString("rmi.service.name");
        java.util.List<String> hosts = new java.util.ArrayList<>();

        try {
            ServerInfo info = UdpDiscoveryClient.discover(
                    config.getInt("udp.timeout.message")
            );
            hosts.add(info.ip());
        } catch (Exception ignored) {
        }

        hosts.add("127.0.0.1");
        hosts.add("localhost");

        for (String host : hosts) {
            try {
                String url = "rmi://" + host + ":" + port + "/" + service;

                IRmiFactory factory = (IRmiFactory) Naming.lookup(url);

                ClientToServer stub = factory.connect();

                Callback callback = new CallBackHandler(messageServerQueue);

                return new RMIConnectionHandler(stub, callback);

            } catch (Exception ignored) {
            }
        }

        throw new FailedConnectionError("Impossibile connettersi (RMI)");
    }

    /**
     * Attempt to create a socket-based connection. The method will perform
     * a UDP discovery to obtain a candidate host and then try to connect to
     * the configured socket port. If discovery fails, it will try localhost
     * addresses.
     *
     * @throws FailedConnectionError when no reachable socket server is found
     */
    private static IConnectionToServer createSocket(
            ConfigLoader config,
            MessageServerQueue messageServerQueue,
            IView iView
    ) throws FailedConnectionError {

        int port = config.getInt("socket.server.port");

        java.util.List<String> hosts = new java.util.ArrayList<>();

        try {
            ServerInfo info = UdpDiscoveryClient.discover(
                    config.getInt("udp.timeout.message")
            );
            hosts.add(info.ip());
        } catch (IOException ignored) {
        }

        hosts.add("127.0.0.1");
        hosts.add("localhost");

        for (String host : hosts) {
            try {
                Socket socket = new Socket(host, port);
                return new SocketConnectionHandler(socket, messageServerQueue, iView);
            } catch (IOException ignored) {
            }
        }

        throw new FailedConnectionError("Impossibile connettersi (Socket)");
    }
}
