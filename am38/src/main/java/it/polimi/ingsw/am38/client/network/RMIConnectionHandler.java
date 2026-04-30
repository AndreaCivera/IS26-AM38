package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.cli.IConnectionToServer;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnectionHandler implements IConnectionToServer {
    private final ClientToServer server;
    Callback clientCallback;

    public RMIConnectionHandler(ClientToServer server, Callback clientCallback) {
        this.server = server;
        this.clientCallback = clientCallback;
    }

    @Override
    public void addPlayer(ColorType color, String playerName) {
        try {
            server.addPlayer(color, playerName, clientCallback);
        } catch (RemoteException e) {
            handleError(e);
        }
    }

    @Override
    public void readyToPlay(Totem totem) {
        try {
            server.readyToPlay(totem);
        }
        catch (RemoteException e){
            handleError(e);
        }

    }

    @Override
    public void setPosition(Integer position, Totem totem) {
        try {
            server.setPosition(totem, position);
        }
        catch (RemoteException e){
            handleError(e);
        }
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuildings, Totem totem) {
        try {
            server.chooseCard(selectedCharacters, selectedBuildings, totem);
        }
        catch (RemoteException e){
            handleError(e);
        }
    }

    private void handleError(Exception e) {
        System.err.println("Errore RMI");
        e.printStackTrace();
    }

}
