package it.polimi.ingsw.am38.network.server.rmi;

import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.server.LobbyGameManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RMI factory responsible for creating one dedicated RmiClientHandler
 * for each client connection.
 *
 * <p>The factory is exported once on a fixed server port, while each
 * created client handler is exported separately.</p>
 */
public class RmiFactory implements IRmiFactory {

    private final LobbyGameManager lobbyGameManager;
    private final Set<RmiClientHandler> activeHandlers = ConcurrentHashMap.newKeySet();

    /**
     * Creates the factory.
     *
     * @param lobbyGameManager shared lobby manager
     */
    public RmiFactory(LobbyGameManager lobbyGameManager) {
        this.lobbyGameManager = lobbyGameManager;
    }

    /**
     * Creates, exports and returns a fresh dedicated remote handler for one client.
     *
     * @return dedicated ClientToServer remote stub
     * @throws RemoteException if export fails
     */
    @Override
    public ClientToServer connect() throws RemoteException {
        RmiClientHandler handler = new RmiClientHandler(lobbyGameManager);

        // Ogni client riceve un handler remoto dedicato
        ClientToServer stub = (ClientToServer) UnicastRemoteObject.exportObject(handler, 0);

        activeHandlers.add(handler);

        System.out.println("[RMI] New dedicated handler created: " + handler.hashCode());

        return stub;
    }

    /**
     * Optional utility to unregister a handler.
     *
     * @param handler handler to remove
     */
    public void unregister(RmiClientHandler handler) {
        activeHandlers.remove(handler);
    }
}
