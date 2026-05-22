package it.polimi.ingsw.am38.model.board.playerHand;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.Serializable;
import java.math.BigInteger;
import java.security.SecureRandom;

public class Totem implements Serializable {
    private final ColorType color;
    private final BigInteger id;
    private final String playerName;

    public Totem(String playerName, ColorType color) {
        this.playerName = playerName;
        this.color = color;

        SecureRandom random = new SecureRandom();
        this.id = new BigInteger(1024, random);
    }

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

    public ColorType getColor() {
        return color;
    }

    public BigInteger getId() {
        return id;
    }

    public String getPlayerName() {
        return playerName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Totem totem = (Totem) o;
        return id.equals(totem.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}