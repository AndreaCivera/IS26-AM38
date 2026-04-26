package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.api.ServerNetwork;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.network.request.rmi.ClientToServer;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class RMIServer extends UnicastRemoteObject implements ServerNetwork, ClientToServer {

    private MessageQueue messageQueue =  new MessageQueue();
    private final Set<ClientCallback> clients = ConcurrentHashMap.newKeySet();

    protected RMIServer() throws RemoteException {
        super();
    }

    @Override
    public void connect(ClientCallback callback) throws RemoteException {
        clients.add(callback);
        callback.onUpdate("Connected to server");
    }

    @Override
    public void disconnect(Totem player) throws RemoteException {
        //TODO
        //clients.remove();
    }

    private MessageQueue getMessageQueue() {
        return messageQueue;
    }

    private void addMessageInQueue(ClientGameMessage msg) {
        this.messageQueue.enqueue(msg);
    }

    @Override
    public void addPlayer(ColorType color, String name, ClientCallback callback) throws RemoteException {
        //TODO
    }

    @Override
    public void readyToPlay(Totem totem, PlayerState playerState, ClientCallback callback) throws RemoteException {
        //TODO…
    }

    @Override
    public void setPosition(Totem totem, Integer position, ClientCallback callback) throws RemoteException {
        //TODO
    }

    @Override
    public void chooseCards(List<CardId> selectedCard, List<CardId> selectedBuilding, Totem totem, ClientCallback callback) throws RemoteException {
        //TODO
    }
}
