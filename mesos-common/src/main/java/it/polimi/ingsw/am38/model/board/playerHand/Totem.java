package it.polimi.ingsw.am38.model.board.playerHand;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.math.BigInteger;
import java.security.SecureRandom;

/**
 * Represents a player's totem.
 * <p>
 * A {@code Totem} uniquely identifies a player through a randomly generated
 * identifier, and also stores the player's name and associated {@link ColorType}.
 * </p>
 *
 * <p>
 * This class implements {@link Serializable} and supports JSON serialization
 * and deserialization through Jackson annotations.
 * </p>
 */
public class Totem implements Serializable {

    /**
     * The color associated with the totem.
     */
    private final ColorType color;

    /**
     * The unique identifier of the totem.
     */
    private final BigInteger id;

    /**
     * The name of the player associated with the totem.
     */
    private final String playerName;

    /**
     * Creates a new totem for the specified player and color.
     * <p>
     * A random unique identifier is automatically generated.
     * </p>
     *
     * @param playerName the name of the player
     * @param color the color associated with the totem
     */
    public Totem(String playerName, ColorType color) {
        this.playerName = playerName;
        this.color = color;

        SecureRandom random = new SecureRandom();
        this.id = new BigInteger(1024, random);
    }

    /**
     * Creates a new totem with the specified player name, color, and identifier.
     * <p>
     * This constructor is mainly intended for JSON deserialization.
     * </p>
     *
     * @param playerName the name of the player
     * @param color the color associated with the totem
     * @param id the unique identifier of the totem
     */
    @JsonCreator
    public Totem(
            @JsonProperty("playerName") String playerName,
            @JsonProperty("color") ColorType color,
            @JsonProperty("id") BigInteger id
    ) {
        this.playerName = playerName;
        this.color = color;
        this.id = id;
    }

    /**
     * Returns the color associated with this totem.
     *
     * @return the totem color
     */
    public ColorType getColor() {
        return color;
    }

    /**
     * Returns the unique identifier of this totem.
     *
     * @return the totem identifier
     */
    public BigInteger getId() {
        return id;
    }

    /**
     * Returns the name of the player associated with this totem.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Compares this totem with another object for equality.
     * <p>
     * Two {@code Totem} objects are considered equal if they have the same identifier.
     * </p>
     *
     * @param o the object to compare with
     * @return {@code true} if the two objects have the same identifier;
     *         {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Totem totem = (Totem) o;
        return id.equals(totem.id);
    }

    /**
     * Returns the hash code of this totem.
     * <p>
     * The hash code is based on the unique identifier.
     * </p>
     *
     * @return the hash code of this totem
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }
}