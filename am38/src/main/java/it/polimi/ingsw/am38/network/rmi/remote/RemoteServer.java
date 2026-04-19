package it.polimi.ingsw.am38.network.rmi.remote;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemoteServer extends Remote {
    void sendMessage(String msg) throws RemoteException;
    void registerClient(Totem totem, RemoteClient client) throws RemoteException;
}
