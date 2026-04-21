package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.network.NetworkController;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Objects;
import java.util.UUID;

public class ConcreteServerRemoteController extends UnicastRemoteObject implements ServerRemoteController {

    private final NetworkController networkController;

    public ConcreteServerRemoteController(NetworkController networkController) throws RemoteException {
        super();
        this.networkController = Objects.requireNonNull(networkController);
    }

    @Override
    public String registerClient(ClientRemoteView clientView) throws RemoteException {
        String connectionId = UUID.randomUUID().toString();

        RmiClientSender sender = new RmiClientSender(clientView);

        // registra la connessione nel tuo registry/controller
        networkController.onConnectionOpened(connectionId, sender, "RMI");

        return connectionId;
    }

    @Override
    public void sendClientMessage(String connectionId, ClientMessage message) throws RemoteException {
        try {
            networkController.onClientMessage(connectionId, message);
        } catch (Exception e) {
            throw new RemoteException("Error while handling client message", e);
        }
    }

    @Override
    public void disconnect(String connectionId) throws RemoteException {
        networkController.onConnectionClosed(connectionId);
    }
}
