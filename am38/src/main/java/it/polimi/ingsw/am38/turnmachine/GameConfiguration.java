package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

public class GameConfiguration {
    private final Integer numOfPlayer;
    private final BigInteger gameId;
    private final String gameName;
    private final List<Totem> totems;

    public GameConfiguration(Integer numOfPlayer, BigInteger gameId, String gameName, List<Totem> totems) {
        this.numOfPlayer = numOfPlayer;
        this.gameId = gameId;
        this.gameName = gameName;
        this.totems = totems;
    }

    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }

    public BigInteger getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }

    public List<Totem> getTotems() {
        return totems;
    }
}
