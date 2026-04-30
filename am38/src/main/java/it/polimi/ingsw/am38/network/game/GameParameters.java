package it.polimi.ingsw.am38.network.game;

import java.math.BigInteger;
import java.security.SecureRandom;

public class GameParameters {
    private final Integer numberOfPlayers;
    private final String gameName;
    private final BigInteger gameId;

    public GameParameters(Integer numberOfPlayers, String gameName) throws IllegalArgumentException {
        if (numberOfPlayers == null || gameName == null) {
            throw new IllegalArgumentException("Arguments cannot be null.");
        }
        else if (numberOfPlayers < 1 || numberOfPlayers > 5) {
            throw new IllegalArgumentException("Number of players must be between 1 and 5.");
        }
        this.numberOfPlayers = numberOfPlayers;
        this.gameName = gameName;
        SecureRandom random = new SecureRandom();
        this.gameId = new BigInteger(1024, random);
    }

    public Integer getNumberOfPlayers() {
        return numberOfPlayers;
    }

    public String getGameName() {
        return gameName;
    }

    public BigInteger getGameId() {
        return gameId;
    }
}
