package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServerRemoteController extends Remote {
    String registerClient(ClientRemoteView clientView) throws RemoteException;
    void sendClientMessage(String connectionId, ClientMessage message) throws RemoteException;
    void disconnect(String connectionId) throws RemoteException;
}