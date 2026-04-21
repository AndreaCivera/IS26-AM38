package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientRemoteView extends Remote {
    void onServerMessage(ServerMessage message) throws RemoteException;
}
