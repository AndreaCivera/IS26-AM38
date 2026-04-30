package it.polimi.ingsw.am38.network.game;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Objects;

public class GameParameters {
    private final Integer numberOfPlayers;
    private final String gameName;

    public GameParameters(Integer numberOfPlayers, String gameName) throws IllegalArgumentException {
        if (numberOfPlayers == null || gameName == null) {
            throw new IllegalArgumentException("Arguments cannot be null.");
        }
        else if (numberOfPlayers < 1 || numberOfPlayers > 5) {
            throw new IllegalArgumentException("Number of players must be between 1 and 5.");
        }
        this.numberOfPlayers = numberOfPlayers;
        this.gameName = gameName;
    }

    public Integer getNumberOfPlayers() {
        return numberOfPlayers;
    }

    public String getGameName() {
        return gameName;
    }

    @Override
    public int hashCode() {
        return Objects.hash(gameName);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        final GameParameters other = (GameParameters) obj;
        return Objects.equals(this.gameName, other.gameName);
    }
}
