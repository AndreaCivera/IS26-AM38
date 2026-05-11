package it.polimi.ingsw.am38.network.game;

import java.io.Serializable;
import java.util.Objects;

public record GameParameters(Integer numberOfPlayers, String gameName) implements Serializable {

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
