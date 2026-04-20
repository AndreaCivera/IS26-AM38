package it.polimi.ingsw.am38.network.rmi.client;

import it.polimi.ingsw.am38.network.api.IVirtualServer;

import java.rmi.RemoteException;

public class RmiVirtualServerProxy implements IVirtualServer {
    private RemoteServer remoteServer;

    @Override
    public void sendMessage(String msg) throws RemoteException {
        remoteServer.sendMessage(msg);
    }
}
