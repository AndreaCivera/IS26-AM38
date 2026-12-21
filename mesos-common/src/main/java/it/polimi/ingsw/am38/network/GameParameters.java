package it.polimi.ingsw.am38.network;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents the immutable configuration parameters of a game lobby.
 *
 * <p>This record stores the number of players associated with a lobby and the
 * lobby name used to identify it. It implements {@link Serializable} so that
 * instances can be transferred through the network when required.</p>
 *
 * <p>The equality and hash code implementations are based only on {@code gameName}.
 * This means that two {@code GameParameters} instances with the same game name are
 * considered to represent the same lobby, regardless of their {@code numberOfPlayers}
 * value.</p>
 *
 * @param numberOfPlayers the number of players configured for the lobby
 * @param gameName the name identifying the lobby
 */
public record GameParameters(Integer numberOfPlayers, String gameName) implements Serializable {

    /**
     * Returns the hash code of this game configuration.
     *
     * <p>Only {@code gameName} is used to compute the hash code, consistently with
     * the equality logic of this record.</p>
     *
     * @return the hash code computed from the game name
     */
    @Override
    public int hashCode() {
        return Objects.hash(gameName);
    }

    /**
     * Compares this game configuration with another object.
     *
     * <p>Two {@code GameParameters} instances are considered equal if they have the
     * same runtime class and the same {@code gameName} value.</p>
     *
     * @param obj the object to compare with this instance
     * @return {@code true} if the specified object represents the same lobby name,
     *         {@code false} otherwise
     */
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