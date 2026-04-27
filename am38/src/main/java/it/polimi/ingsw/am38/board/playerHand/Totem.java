package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.network.message.PlayerState;

import java.math.BigInteger;
import java.security.SecureRandom;

public class Totem {

    private final ColorType color;
    private final BigInteger id;
    private final String playerName;
    private PlayerState playerState;

    public Totem(String playerName, ColorType color) {
        this.playerName = playerName;
        this.color = color;
        this.playerState = PlayerState.WAITING_FOR_PLAY;

        SecureRandom random = new SecureRandom();
        this.id = new BigInteger(1024, random);
    }

    public PlayerState getPlayerState() {
        return playerState;
    }

    public void setPlayerState(PlayerState playerState) {
        this.playerState = playerState;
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
