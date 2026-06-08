package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.Objects;

/**
 * Represents a virtual totem on the client side.
 * <p>
 * A virtual totem identifies a player through their color and player name.
 * It is used by the virtual model to compare players and associate game data
 * with the correct player.
 */
public class VirtualTotem {

    /**
     * Color associated with the player.
     */
    private final ColorType colorType;

    /**
     * Name of the player associated with this totem.
     */
    private final String playerName;

    /**
     * Creates a new virtual totem.
     *
     * @param colorType the color associated with the player
     * @param playerName the name of the player
     */
    public VirtualTotem(ColorType colorType, String playerName) {
        this.colorType = colorType;
        this.playerName = playerName;
    }

    /**
     * Returns the color associated with this virtual totem.
     *
     * @return the totem color
     */
    public ColorType getColorType() {
        return colorType;
    }

    /**
     * Returns the player name associated with this virtual totem.
     *
     * @return the player name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Compares this virtual totem with a model {@link Totem}.
     * <p>
     * The two totems are considered matching when they have the same color and
     * player name.
     *
     * @param totem the model totem to compare with
     * @return {@code true} if the given totem matches this virtual totem, {@code false} otherwise
     */
    public Boolean compare(Totem totem) {
        return totem.getColor() == colorType &&
                totem.getPlayerName().equals(playerName);
    }

    /**
     * Checks whether this virtual totem is equal to another object.
     *
     * @param o the object to compare with
     * @return {@code true} if the object is a virtual totem with the same color
     *         and player name, {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof VirtualTotem that)) return false;

        return colorType == that.colorType && Objects.equals(playerName, that.playerName);
    }

    /**
     * Returns the hash code of this virtual totem.
     *
     * @return the hash code based on color and player name
     */
    @Override
    public int hashCode() {
        return Objects.hash(colorType, playerName);
    }
}