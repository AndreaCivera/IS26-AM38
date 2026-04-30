package it.polimi.ingsw.am38.virtualserver.messages.clientaction.requests;

import it.polimi.ingsw.am38.board.playerHand.ColorType;

public class AddPlayer extends GameEvent {
    private final ColorType color;
    private final String playerName;

    public AddPlayer(ColorType color, String playerName) {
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
