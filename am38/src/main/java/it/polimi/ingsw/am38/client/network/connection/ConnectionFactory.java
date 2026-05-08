package it.polimi.ingsw.am38.client.network.connection;

import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.*;
import it.polimi.ingsw.am38.client.network.connection.rmi.CallBackHandler;
import it.polimi.ingsw.am38.network.ConfigLoader;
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
            default -> throw new IllegalArgumentException("Protocollo non supportato");
        };
    }

    private static IConnectionToServer createRMI(ConfigLoader config, MessageServerQueue messageServerQueue) throws FailedConnectionError {

        try {
            ServerInfo info = UdpDiscoveryClient.discover(config.getInt("rmi.udp.timeout.message"));

            String url = "rmi://" + info.ip + ":" + info.port + "/" + info.service;

            ClientToServer stub = (ClientToServer) Naming.lookup(url);

            System.setProperty("java.rmi.server.hostname", info.ip);
            Callback callback = new CallBackHandler(messageServerQueue);

            return new RMIConnectionHandler(stub, callback);

        } catch (Exception e) {
            throw new FailedConnectionError("Errore Connessione RMI (discovery): " + e.getMessage());
        }
    }

    private static IConnectionToServer createSocket(ConfigLoader config, MessageServerQueue messageServerQueue) throws FailedConnectionError {
        String host = config.getString("server.host");
        int port = config.getInt("socket.server.port");
        try {
            Socket socketClient = new Socket(host, port);
            return new SocketConnectionHandler(socketClient, messageServerQueue);
        } catch (IOException e) {
            throw new FailedConnectionError("Errore Connessione TCP");
        }
    }
}

