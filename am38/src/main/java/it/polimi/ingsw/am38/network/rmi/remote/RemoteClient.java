package it.polimi.ingsw.am38.network.rmi.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteClient extends Remote {
    void onServerMessage(String msg) throws RemoteException;
}
