package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public class GameConfiguration {
    private final Integer numOfPlayer;
    private final Integer gameId;
    private final String gameName;
    private final List<Totem> totems;

    public GameConfiguration(Integer numOfPlayer, Integer gameId, String gameName, List<Totem> totems) {
        this.numOfPlayer = numOfPlayer;
        this.gameId = gameId;
        this.gameName = gameName;
        this.totems = totems;
    }

    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }

    public Integer getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public List<Totem> getTotems() {
        return totems;
    }
}
