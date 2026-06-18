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
 * Factory used to create client-side connections to the game server.
 *
 * <p>This class centralizes the creation of network connections using the selected
 * {@link ConnectionProtocol}. Depending on the requested protocol, it creates either
 * an RMI-based connection handler or a TCP socket-based connection handler.</p>
 *
 * <p>The factory first attempts to discover a server on the local network through
 * {@link UdpDiscoveryClient}. If discovery fails or the discovered host cannot be
 * reached, the factory falls back to localhost addresses.</p>
 */
public class ConnectionFactory {

    /**
     * Creates a connection to the server using the specified protocol.
     *
     * @param protocol the protocol to use for the connection
     * @param config the configuration loader containing ports, timeouts and service names
     * @param messageServerQueue the queue used to collect messages received from the server
     * @param view the client view used by socket-based connection handling
     * @return an implementation of {@link IConnectionToServer} for the selected protocol
     * @throws IllegalArgumentException if the specified protocol is not supported
     * @throws FailedConnectionError if no connection can be established with the selected protocol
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
     * Creates an RMI-based connection to the server.
     *
     * <p>The method builds a list of candidate hosts starting from the result of UDP
     * discovery, when available, and then adds localhost fallback addresses. For each
     * candidate host, it attempts to look up the remote {@link IRmiFactory}, requests
     * a dedicated {@link ClientToServer} remote handler and creates an
     * {@link RMIConnectionHandler} with a client-side {@link Callback}.</p>
     *
     * @param config the configuration loader containing the RMI registry port and service name
     * @param messageServerQueue the queue used by the callback to deliver server messages
     * @return an RMI connection handler used to communicate with the server
     * @throws FailedConnectionError if no reachable RMI service can be found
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
     * Creates a TCP socket-based connection to the server.
     *
     * <p>The method builds a list of candidate hosts starting from the result of UDP
     * discovery, when available, and then adds localhost fallback addresses. For each
     * candidate host, it attempts to open a socket on the configured server port. The
     * first successful socket connection is wrapped in a {@link SocketConnectionHandler}.</p>
     *
     * @param config the configuration loader containing the socket server port and discovery timeout
     * @param messageServerQueue the queue used to deliver messages received from the server
     * @param iView the client view used by the socket connection handler
     * @return a socket connection handler used to communicate with the server
     * @throws FailedConnectionError if no reachable socket server can be found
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