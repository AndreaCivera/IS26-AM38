package it.polimi.ingsw.am38.board.playerHand;

import java.math.BigInteger;
import java.security.SecureRandom;

public class Totem {

    private final ColorType color;
    private final BigInteger id;
    private final String playerName;

    public Totem(String playerName, ColorType color) {
        this.playerName = playerName;
        this.color = color;

        SecureRandom random = new SecureRandom();
        this.id = new BigInteger(1024, random);
    }

    public ColorType getColor() {
        return color;
    }

    public int getId() {
        return id.intValue();
    }

    public String getPlayerName() {
        return playerName;
    }
}
