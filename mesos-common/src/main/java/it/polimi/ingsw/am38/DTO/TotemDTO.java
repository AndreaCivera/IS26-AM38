package it.polimi.ingsw.am38.DTO;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.io.Serializable;

/**
 * Serializable player identity used in network messages.
 */
public class TotemDTO implements Serializable {

    /**
     * The player's selected color.
     */
    private final ColorType colorType;

    /**
     * The player's display name.
     */
    private final String playerName;

    /**
     * Creates a DTO from serialized player identity fields.
     *
     * @param colorType the player's color
     * @param playerName the player's name
     */
    @JsonCreator
    public TotemDTO(
            @JsonProperty("colorType") ColorType colorType,
            @JsonProperty("playerName") String playerName
    ) {
        this.colorType = colorType;
        this.playerName = playerName;
    }

    /**
     * Creates a DTO from a domain totem.
     *
     * @param totem the source totem, or {@code null} for an empty identity
     */
    public TotemDTO(Totem totem) {
        if (totem == null) {
            this.colorType = null;
            this.playerName = null;
        } else {
            this.colorType = totem.getColor();
            this.playerName = totem.getPlayerName();
        }
    }

    /**
     * Returns the player's color.
     *
     * @return the player's color
     */
    public ColorType getColorType() {
        return colorType;
    }

    /**
     * Returns the player's name.
     *
     * @return the player's name
     */
    public String getPlayerName() {
        return playerName;
    }
}