package it.polimi.ingsw.am38.network.api;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientCallback extends Remote {
    void onUpdate(Object update) throws RemoteException;
    void onError(String message) throws RemoteException;
}
