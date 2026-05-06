package it.polimi.ingsw.am38.client.network.connection;

import it.polimi.ingsw.am38.client.exceptions.FailedConnectionError;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.ClientUpdateHandler;
import it.polimi.ingsw.am38.client.network.MessageServerQueue;
import it.polimi.ingsw.am38.client.network.RMIConnectionHandler;
import it.polimi.ingsw.am38.client.network.SocketConnectionHandler;
import it.polimi.ingsw.am38.client.network.connection.rmi.CallBackHandler;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.io.IOException;
import java.lang.classfile.MethodElement;
import java.net.Socket;
import java.rmi.Naming;

public class ConnectionFactory {
    public static IConnectionToServer createConnection(
            ConnectionProtocol protocol,
            ConfigLoader config,
            MessageServerQueue messageServerQueue
    ) {
        switch (protocol) {
            case RMI:
                Callback callback = new CallBackHandler(messageServerQueue);
                return createRMI(config, callback);

            case SOCKET:
                return createSocket(config, messageServerQueue);

            default:
                throw new IllegalArgumentException("Protocollo non supportato");
        }
    }

    private static IConnectionToServer createRMI(ConfigLoader config, Callback callback) throws FailedConnectionError{
        try {
            String host = config.getString("server.host");
            int port = config.getInt("rmi.registry.port");
            String service = config.getString("rmi.service.name");

            String url = "rmi://" + host + ":" + port + "/" + service;
            ClientToServer stub =
                    (ClientToServer) Naming.lookup(url);

            return new RMIConnectionHandler(stub, callback);

        } catch (Exception e) {
            throw new FailedConnectionError("Errore Connessione RMI");
        }
    }

    private static IConnectionToServer createSocket(ConfigLoader config, ClientUpdateHandler clientUpdateHandler) throws FailedConnectionError {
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

