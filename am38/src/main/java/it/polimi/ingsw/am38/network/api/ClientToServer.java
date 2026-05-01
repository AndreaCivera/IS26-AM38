package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;


import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ClientToServer extends Remote {
    List<GameParameters> getGames() throws RemoteException;

    void selectLobbyGame(String gameName) throws ConnectionException;

    void addPlayer(ColorType color, String name, Callback callback) throws ConnectionException;

    void readyToPlay() throws ConnectionException;

    void setPosition(Integer position) throws RemoteException;

    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException;

    void ping(Totem totem) throws RemoteException;
}
