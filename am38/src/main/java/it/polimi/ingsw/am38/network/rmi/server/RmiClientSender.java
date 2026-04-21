package it.polimi.ingsw.am38.network.rmi.server;

import it.polimi.ingsw.am38.network.send.IClientSender;
import it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates.ServerMessage;

import java.rmi.RemoteException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class RmiClientSender implements IClientSender {

    private final ClientRemoteView clientStub;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public RmiClientSender(ClientRemoteView clientStub) {
        this.clientStub = Objects.requireNonNull(clientStub);
    }

    @Override
    public synchronized void send(ServerMessage message) throws Exception {
        if (!isAlive()) {
            throw new IllegalStateException("RMI channel is closed");
        }
        try {
            clientStub.onServerMessage(message);
        } catch (RemoteException e) {
            closed.set(true);
            throw e;
        }
    }

    @Override
    public void close() {
        closed.set(true);
    }

    @Override
    public boolean isAlive() {
        return !closed.get();
    }
}
