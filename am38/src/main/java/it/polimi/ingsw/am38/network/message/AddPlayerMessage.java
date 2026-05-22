package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;

public class AddPlayerMessage extends ClientMessage {

    private final ColorType color;
    private final String playerName;

    @JsonCreator
    public AddPlayerMessage(
            @JsonProperty("color") ColorType color,
            @JsonProperty("playerName") String playerName
    ) {
        this.color = color;
        this.playerName = playerName;
    }

    public ColorType getColor() {
        return color;
    }

    public String getPlayerName() {
        return playerName;
    }
}