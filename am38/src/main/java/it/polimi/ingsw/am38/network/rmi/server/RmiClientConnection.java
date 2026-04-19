package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.network.core.IClientConnection;
import it.polimi.ingsw.am38.network.rmi.remote.RemoteClient;

import java.rmi.RemoteException;

public class RmiClientConnection implements IClientConnection {
    private RemoteClient remoteClient;

    public RmiClientConnection(RemoteClient client) {
        this.remoteClient = client;
    }

    @Override
    public void send(String msg) throws RemoteException {
        remoteClient.onServerMessage(msg);
    }

    @Override
    public void close() {

    }
}
