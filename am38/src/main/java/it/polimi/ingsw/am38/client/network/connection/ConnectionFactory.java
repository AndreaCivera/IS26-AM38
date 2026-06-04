package it.polimi.ingsw.am38.client.network.connection;

import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.network.handlemessage.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.rmi.RMIConnectionHandler;
import it.polimi.ingsw.am38.client.network.socket.SocketConnectionHandler;
import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.rmi.CallBackHandler;
import it.polimi.ingsw.am38.utlis.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.io.IOException;
import java.net.Socket;
import java.rmi.Naming;

public class ConnectionFactory {
    public static IConnectionToServer createConnection(
            ConnectionProtocol protocol,
            ConfigLoader config,
            MessageServerQueue messageServerQueue
    ) {
        return switch (protocol) {
            case RMI -> createRMI(config, messageServerQueue);
            case SOCKET -> createSocket(config, messageServerQueue);
            default -> throw new IllegalArgumentException("Protocol not supported");
        };
    }

    private static IConnectionToServer createRMI(ConfigLoader config, MessageServerQueue messageServerQueue) throws FailedConnectionError {
        int port = config.getInt("rmi.registry.port");
        String service = config.getString("rmi.service.name");
        java.util.List<String> hosts = new java.util.ArrayList<>();

        try {
            ServerInfo info = UdpDiscoveryClient.discover(
                    config.getInt("udp.timeout.message")
            );
            hosts.add(info.ip());
        } catch (Exception _) {
        }

        hosts.add("127.0.0.1");
        hosts.add("localhost");

        for (String host : hosts) {
            try {
                String url = "rmi://" + host + ":" + port + "/" + service;

                ClientToServer stub = (ClientToServer) Naming.lookup(url);
                Callback callback = new CallBackHandler(messageServerQueue);

                return new RMIConnectionHandler(stub, callback);

            } catch (Exception ignored) {}
        }

        throw new FailedConnectionError("Impossibile connettersi (RMI)");
    }

    private static IConnectionToServer createSocket( ConfigLoader config, MessageServerQueue messageServerQueue) throws FailedConnectionError {

        int port = config.getInt("socket.server.port");

        java.util.List<String> hosts = new java.util.ArrayList<>();

        try {
            ServerInfo info = UdpDiscoveryClient.discover(
                    config.getInt("udp.timeout.message")
            );
            hosts.add(info.ip());
        } catch (IOException _) {
        }

        hosts.add("127.0.0.1");
        hosts.add("localhost");

        for (String host : hosts) {
            try {
                Socket socket = new Socket(host, port);
                return new SocketConnectionHandler(socket, messageServerQueue);
            } catch (IOException ignored) {}
        }

        throw new FailedConnectionError("Impossibile connettersi (Socket)");
    }

}

