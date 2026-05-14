package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.client.network.PingAction;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.rmi.RemoteException;
import java.util.List;

public interface IConnectionToServer extends PingAction {
    void showGames() throws RemoteException;

    void selectLobbyGame(String gameName) throws ConnectionException, RemoteException;

    void addPlayer(ColorType color, String name) throws ConnectionException, RemoteException;

    void readyToPlay() throws ConnectionException, RemoteException;

    void setPosition(Integer position) throws RemoteException;

    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException;

    void ping() throws PingException;

    void addNewGameLobby(GameParameters gameParameters) throws ConnectionException, RemoteException;

    void reconnect(Totem totem, String gameId) throws ConnectionException, RemoteException;

    void showPlayersInLobby() throws ConnectionException, RemoteException;
}
