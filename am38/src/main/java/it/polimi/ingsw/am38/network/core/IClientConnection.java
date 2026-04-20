package it.polimi.ingsw.am38.network.core;

import java.rmi.RemoteException;

public interface IClientConnection {
    void send(String msg) throws RemoteException;
    void close();
    void receive(String msg) throws RemoteException;
}
