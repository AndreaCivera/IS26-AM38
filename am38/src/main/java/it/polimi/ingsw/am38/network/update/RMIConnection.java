package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.network.api.ClientCallback;

import java.rmi.RemoteException;

public class RMIConnection implements IConnection {

    private final ClientCallback callback;

    public RMIConnection(ClientCallback callback) {
        this.callback = callback;
    }

    @Override
    public void send(String message) {
        /*
        try {
            callback.receive(message);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
         */
    }

    @Override
    public void close() {
        // opzionale: rimozione dal registry
    }
}
