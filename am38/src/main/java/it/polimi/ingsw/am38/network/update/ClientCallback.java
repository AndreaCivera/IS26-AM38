package it.polimi.ingsw.am38.network.update;

import java.rmi.RemoteException;

import java.rmi.Remote;

public interface ClientCallback extends Remote {
    void receive(String message) throws RemoteException;
}
