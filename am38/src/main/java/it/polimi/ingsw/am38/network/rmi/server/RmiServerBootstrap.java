package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.network.NetworkController;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RmiServerBootstrap {

    public void start(NetworkController networkController, int port, String bindingName) throws Exception {
        Registry registry = LocateRegistry.createRegistry(port);
        ServerRemoteController remoteObj = new ConcreteServerRemoteController(networkController);
        registry.rebind(bindingName, remoteObj);
    }
}
