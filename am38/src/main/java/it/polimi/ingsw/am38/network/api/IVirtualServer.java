package it.polimi.ingsw.am38.network.api;

import java.rmi.RemoteException;

public interface IVirtualServer {
    void sendMessage(String msg) throws RemoteException;
}
