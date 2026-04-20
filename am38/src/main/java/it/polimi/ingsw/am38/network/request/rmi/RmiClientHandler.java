package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.network.request.IMessageReceiver;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientMessage;

import java.rmi.server.UnicastRemoteObject;

public class RmiClientHandler extends UnicastRemoteObject implements ClientToServer {

    private final IMessageReceiver receiver;

    protected RmiClientHandler(IMessageReceiver receiver) throws Exception {
        this.receiver = receiver;
    }

    @Override
    public void sendAction(ClientMessage message) {
        receiver.handle(message);
    }
}
