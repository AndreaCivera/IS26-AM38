package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.Objects;

public class VirtualTotem {

    private final ColorType colorType;
    private final String playerName;

    public VirtualTotem(ColorType colorType, String playerName) {
        this.colorType = colorType;
        this.playerName = playerName;
    }

    public ColorType getColorType() {
        return colorType;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Boolean compare(Totem totem) {
        return totem.getColor() == colorType &&
                totem.getPlayerName().equals(playerName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VirtualTotem that)) return false;

        return colorType == that.colorType &&
                Objects.equals(playerName, that.playerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(colorType, playerName);
    }
}