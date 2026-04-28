package it.polimi.ingsw.am38.network.rmi.client;

import it.polimi.ingsw.am38.network.core.IClientConnection;
import it.polimi.ingsw.am38.network.send.IClientSender;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ConcreteRemoteClient extends UnicastRemoteObject implements IClientSender {
    protected ConcreteRemoteClient() throws RemoteException {
    }

    @Override
    public void send(ServerMessage message) throws Exception {

    }

    @Override
    public void close() {

    }

    @Override
    public boolean isAlive() {
        return false;
    }
}
