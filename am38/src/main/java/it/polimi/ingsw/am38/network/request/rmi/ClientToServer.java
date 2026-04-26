package it.polimi.ingsw.am38.network.request.rmi;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.api.ClientCallback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ClientToServer extends Remote {
    void addPlayer(ColorType color, String name, ClientCallback callback) throws RemoteException;

    void readyToPlay(Totem totem) throws RemoteException;

    void setPosition(Totem totem, Integer position) throws RemoteException;

    void chooseCard(List<CardDTO> selectedCard, List<CardDTO> selectedBuilding, Totem totem) throws RemoteException;
}
