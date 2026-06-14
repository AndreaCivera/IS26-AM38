package it.polimi.ingsw.am38.network.server.rmi;

import it.polimi.ingsw.am38.network.api.ClientToServer;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Remote factory used to create one dedicated ClientToServer handler
 * for each connecting RMI client.
 */
public interface IRmiFactory extends Remote {

    /**
     * Creates a dedicated remote handler for a single client.
     *
     * @return a fresh ClientToServer stub
     * @throws RemoteException if RMI export fails
     */
    ClientToServer connect() throws RemoteException;
}