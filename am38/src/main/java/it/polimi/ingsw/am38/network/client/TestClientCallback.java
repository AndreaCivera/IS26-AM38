package it.polimi.ingsw.am38.network.client;

import it.polimi.ingsw.am38.network.api.ClientCallback;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class TestClientCallback extends UnicastRemoteObject implements ClientCallback {

    public TestClientCallback() throws RemoteException {}

    @Override
    public void onUpdate(Object update) throws RemoteException {
        System.out.println("UPDATE DAL SERVER: " + update);
    }

    @Override
    public void onError(String message) throws RemoteException {
        System.err.println("ERRORE DAL SERVER: " + message);
    }
}