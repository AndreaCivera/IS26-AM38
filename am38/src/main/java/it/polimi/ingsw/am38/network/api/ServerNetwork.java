package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServerNetwork extends Remote {
    void connect(ClientCallback callback) throws RemoteException;
    void disconnect(Totem player) throws RemoteException;
}
