package it.polimi.ingsw.am38.client.network.api;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.network.ping.PingAction;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.DTO.CardDTO;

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

    void disconnectFromPlay();

    void showLeaderBoard(Integer numOfPlayer);
}
