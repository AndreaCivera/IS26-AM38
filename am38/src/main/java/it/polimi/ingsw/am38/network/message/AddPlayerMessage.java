package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.board.playerHand.ColorType;

public class AddPlayerMessage extends ClientMessage {
    private final ColorType color;
    private final String playerName;

    public AddPlayerMessage(ColorType color, String playerName) {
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
