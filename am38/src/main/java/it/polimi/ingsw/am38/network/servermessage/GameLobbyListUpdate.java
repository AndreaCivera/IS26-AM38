package it.polimi.ingsw.am38.network.servermessage;

import it.polimi.ingsw.am38.network.game.GameParameters;

import java.util.List;

public class GameLobbyListUpdate extends ServerMessage{
    private final List<GameParameters> gameList;

    public GameLobbyListUpdate(List<GameParameters> gameList) {
        this.gameList = gameList;
    }

    public List<GameParameters> getGameList() {
        return gameList;
    }
}
