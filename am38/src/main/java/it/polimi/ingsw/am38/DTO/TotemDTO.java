package it.polimi.ingsw.am38.DTO;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.io.Serializable;

public class TotemDTO implements Serializable {

    private final ColorType colorType;
    private final String playerName;

    @JsonCreator
    public TotemDTO(
            @JsonProperty("colorType") ColorType colorType,
            @JsonProperty("playerName") String playerName
    ) {
        this.colorType = colorType;
        this.playerName = playerName;
    }

    public TotemDTO(Totem totem) {
        if (totem == null) {
            this.colorType = null;
            this.playerName = null;
        } else {
            this.colorType = totem.getColor();
            this.playerName = totem.getPlayerName();
        }
    }

    public ColorType getColorType() {
        return colorType;
    }

    public String getPlayerName() {
        return playerName;
    }
}