package it.polimi.ingsw.am38.network;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable parameters that identify a game lobby.
 *
 * <p>This record holds the number of players and the unique game name used
 * to identify a lobby. It implements {@link Serializable} so instances can
 * be transmitted or stored if necessary.</p>
 *
 * <p>Equality and hash code are based only on the {@code gameName} field to
 * allow treating lobbies with the same name as identical regardless of the
 * number-of-players value.</p>
 *
 * @param numberOfPlayers maximum number of players for the lobby
 * @param gameName unique name identifying the lobby
 */
public record GameParameters(Integer numberOfPlayers, String gameName) implements Serializable {

    /**
     * Computes the hash code for this GameParameters.
     *
     * <p>Only {@code gameName} is used for hashing to reflect the identity
     * semantics used in this application.</p>
     *
     * @return the computed hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(gameName);
    }

    /**
     * Compares this instance with another object for equality.
     *
     * <p>Two {@code GameParameters} instances are considered equal when they are
     * of the same class and their {@code gameName} fields are equal.</p>
     *
     * @param obj the object to compare with
     * @return {@code true} if equal, {@code false} otherwise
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