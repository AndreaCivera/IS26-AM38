package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.network.PlayerConnectionValidator;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.request.ClientMessageHandler;
import it.polimi.ingsw.am38.network.request.rmi.ClientToServer;
import it.polimi.ingsw.am38.network.request.rmi.RmiClientHandler;

import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {

    public static void launch(SessionManager sessionManager, ClientMessageHandler clientMessageHandler) throws Exception {
        try {

            PlayerConnectionValidator validator = new PlayerConnectionValidator(sessionManager);
            ClientToServer server = new RmiClientHandler(sessionManager, clientMessageHandler);

            Registry registry = LocateRegistry.createRegistry(1099);
            registry.rebind("GAME_SERVER", (Remote) server);

            System.out.println("Server RMI pronto");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
