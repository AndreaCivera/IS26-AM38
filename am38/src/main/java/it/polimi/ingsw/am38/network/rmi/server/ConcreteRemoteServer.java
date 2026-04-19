package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.core.ConnectionRegistry;
import it.polimi.ingsw.am38.network.core.ServerMessageDispatcher;
import it.polimi.ingsw.am38.network.rmi.remote.RemoteClient;
import it.polimi.ingsw.am38.network.rmi.remote.RemoteServer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ConcreteRemoteServer extends UnicastRemoteObject implements RemoteServer {
    private ServerMessageDispatcher dispatcher;
    private ConnectionRegistry registry;

    protected ConcreteRemoteServer() throws RemoteException {
    }

    @Override
    public void sendMessage(String json) throws RemoteException {
        dispatcher.dispatch(json);
    }

    @Override
    public void registerClient(Totem totem, RemoteClient client) throws RemoteException {
        registry.register(totem, new RmiClientConnection(client));
    }
}
