package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;


import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface ClientToServer extends Remote {
    List<GameParameters> getGames() throws RemoteException;

    void selectLobbyGame(String gameName, Callback callback) throws RemoteException;

    void addPlayer(ColorType color, String name) throws RemoteException;

    void readyToPlay() throws RemoteException, ConnectionException;

    void setPosition(Integer position) throws RemoteException;

    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException;

    void ping() throws RemoteException;

    void addNewGameLobby(GameParameters game) throws RemoteException;

    void showPlayerInLobby() throws ConnectionException, RemoteException;

    void reconnect(Totem totem, String gameId, Callback callback) throws ConnectionException, RemoteException;

    void quitFromGame() throws ConnectionException,RemoteException;

    void handleDBScoring(Integer numOfPlayer, Callback callback) throws ConnectionException, RemoteException;
}
