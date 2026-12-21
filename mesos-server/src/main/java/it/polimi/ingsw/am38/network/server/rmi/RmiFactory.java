package it.polimi.ingsw.am38.network.server.rmi;

import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.api.IRmiFactory;
import it.polimi.ingsw.am38.network.server.LobbyGameManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Factory used to create dedicated RMI handlers for client connections.
 *
 * <p>This factory is exposed remotely and allows clients to obtain a dedicated
 * {@link ClientToServer} remote stub. For each connection request, a new
 * {@link RmiClientHandler} is created, exported as a remote object and returned
 * to the client.</p>
 *
 * <p>The factory keeps references to the created handlers in order to prevent them
 * from being garbage collected while they are still active.</p>
 */
public class RmiFactory implements IRmiFactory {

    private final LobbyGameManager lobbyGameManager;
    private final Set<RmiClientHandler> activeHandlers = ConcurrentHashMap.newKeySet();

    /**
     * Creates a new RMI factory associated with the specified lobby game manager.
     *
     * @param lobbyGameManager the lobby manager shared by the created client handlers
     */
    public RmiFactory(LobbyGameManager lobbyGameManager) {
        this.lobbyGameManager = lobbyGameManager;
    }

    /**
     * Creates, exports and returns a dedicated remote handler for a client.
     *
     * <p>The created {@link RmiClientHandler} is exported through
     * {@link UnicastRemoteObject#exportObject(java.rmi.Remote, int)} using an anonymous
     * port, then returned as a {@link ClientToServer} stub.</p>
     *
     * @return the remote stub used by the client to communicate with the server
     * @throws RemoteException if the handler cannot be exported as a remote object
     */
    @Override
    public ClientToServer connect() throws RemoteException {
        RmiClientHandler handler = new RmiClientHandler(lobbyGameManager);

        ClientToServer stub = (ClientToServer) UnicastRemoteObject.exportObject(handler, 0);

        activeHandlers.add(handler);

        return stub;
    }
}