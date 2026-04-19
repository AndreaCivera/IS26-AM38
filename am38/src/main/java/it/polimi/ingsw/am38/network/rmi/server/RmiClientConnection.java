package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.network.core.IClientConnection;
import it.polimi.ingsw.am38.network.rmi.remote.RemoteClient;

public class RmiClientConnection implements IClientConnection {
    private RemoteClient remoteClient;

    @Override
    public void send(String msg) {
        
    }

    @Override
    public void close() {

    }
}
