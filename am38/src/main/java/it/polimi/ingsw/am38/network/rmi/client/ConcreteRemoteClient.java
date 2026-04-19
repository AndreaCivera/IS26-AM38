package it.polimi.ingsw.am38.network.rmi.client;

import it.polimi.ingsw.am38.network.rmi.remote.RemoteClient;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ConcreteRemoteClient extends UnicastRemoteObject implements RemoteClient {
    protected ConcreteRemoteClient() throws RemoteException {
    }

    @Override
    public void onServerMessage(String msg) throws RemoteException {

    }
}
