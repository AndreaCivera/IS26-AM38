package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.rmi.RemoteException;

public interface IVirtualView {
    void updateView(ServerMessage updateMessage) throws RemoteException;
}
