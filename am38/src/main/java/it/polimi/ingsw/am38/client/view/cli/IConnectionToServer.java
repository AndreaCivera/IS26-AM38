package it.polimi.ingsw.am38.client.view.cli;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.exceptions.PingException;
import it.polimi.ingsw.am38.client.network.ping.PingAction;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.rmi.RemoteException;
import java.util.List;

public interface IConnectionToServer extends PingAction {
    void showGames();

    void selectLobbyGame(String gameName);

    void addPlayer(ColorType color, String name);

    void readyToPlay();

    void setPosition(Integer position);

    void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding);

    void ping();

    void addNewGameLobby(GameParameters gameParameters);

    void reconnect(Totem totem, String gameId);

    void showPlayersInLobby();
}
