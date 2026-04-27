package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ChooseCardRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.SetPositionRequest;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RmiClientHandler extends UnicastRemoteObject implements ClientToServer{
    private final SessionManager sessionManager;
    private final MessageQueue messageQueue;

    protected RmiClientHandler(SessionManager sessionManager, MessageQueue messageQueue) throws Exception {
        this.sessionManager = sessionManager;
        this.messageQueue = messageQueue;
    }

    @Override
    public void addPlayer(ColorType color, String name, ClientCallback callback) throws RemoteException {
        if (!sessionManager.isAlreadyChosen(color, name)) {
            Totem t = new Totem(name, color);
            sessionManager.getPlayerSession(t).markClientAlive();
            sessionManager.addPlayer(t, new PlayerSession(t, new RMIConnection(callback)));
        }
        else{
            //TODO
            throw new RemoteException("Player is already chosen");
        }
    }

    @Override
    public void readyToPlay(Totem totem) throws RemoteException {
        if (sessionManager.isConnected(totem)){
            sessionManager.getPlayerSession(totem).markClientAlive();
            sessionManager.setState(totem, PlayerState.READY_TO_PLAY);
        }
        else {
            //TODO
            throw new RemoteException("Player is not connected");
        }
    }

    @Override
    public void setPosition(Totem totem, Integer position) throws RemoteException{
        sessionManager.getPlayerSession(totem).markClientAlive();
        messageQueue.enqueue(new SetPositionRequest(totem, position));
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding, Totem totem) throws RemoteException{
        sessionManager.getPlayerSession(totem).markClientAlive();
        List<CardId> cardIds = new ArrayList<>();
        if (selectedCharacters != null) {
            for (CardDTO card : selectedCharacters) {
                cardIds.add(card.Id());
            }

        }
        if (selectedBuilding != null) {
            for (CardDTO card : selectedCharacters) {
                cardIds.add(card.Id());
            }
        }
        messageQueue.enqueue(new ChooseCardRequest(totem, cardIds, totem));
    }

    @Override
    public void ping(Totem totem) throws RemoteException {
        if (sessionManager.isConnected(totem)){
            sessionManager.getPlayerSession(totem).markClientAlive();
        }
        else {
            //TODO
            throw new RemoteException("Player is not connected");
        }
    }
}
