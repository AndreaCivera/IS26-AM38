package it.polimi.ingsw.am38.network.request.rmi;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.InvalidFormatActionException;
import it.polimi.ingsw.am38.network.SessionManager;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.api.ServerNetwork;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.client.ClientMessageHandler;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ChooseCardRequest;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.ClientGameMessage;
import it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests.SetPositionRequest;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RmiClientHandler extends UnicastRemoteObject implements ServerNetwork, ClientToServer {

    private final SessionManager sessionManager;
    private final ClientMessageHandler handler;
    private final ObjectMapper mapper = new ObjectMapper();

    protected RmiClientHandler(SessionManager sessionManager, ClientMessageHandler handler) throws Exception {
        this.sessionManager = sessionManager;
        this.handler = handler;
    }

    @Override
    public void addPlayer(ColorType color, String name, ClientCallback callback) throws RemoteException {
        if (!sessionManager.isAlreadyChosen(color, name)) {
            sessionManager.addPlayer(new Totem(name, color), new RMIConnection(callback));
        }
        else{
            //TODO
            throw new RemoteException("Player is already chosen");
        }
    }

    @Override
    public void readyToPlay(Totem totem, PlayerState playerState, ClientCallback callback) throws RemoteException {
        if (sessionManager.isConnected(totem)){
            sessionManager.setState(totem, playerState);
        }
        else {
            //TODO
            throw new RemoteException("Player is not connected");
        }
    }

    @Override
    public void setPosition(Totem totem, Integer position, ClientCallback callback) throws RemoteException{
        dispatch(new SetPositionRequest(totem, position));
    }

    @Override
    public void chooseCards(List<CardId> selectedCard, List<CardId> selectedBuilding, Totem totem, ClientCallback callback) throws RemoteException{
        List<CardId> cardIds = new ArrayList<>();
        if (selectedCard != null) {
            cardIds.addAll(selectedCard);
        }
        if (selectedBuilding != null) {
            cardIds.addAll(selectedBuilding);
        }
        dispatch(new ChooseCardRequest(totem, cardIds, totem));
    }

    private void dispatch(ClientGameMessage message) {
        try {
            handler.handle(mapper.writeValueAsString(message));
        } catch (JsonProcessingException | InvalidFormatActionException e) {
            throw new RuntimeException("Unable to dispatch message", e);
        }
    }

    @Override
    public void connect(ClientCallback callback) throws RemoteException {

    }

    @Override
    public void disconnect(Totem player) throws RemoteException {

    }
}
