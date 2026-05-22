package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;

public class AddSocketPlayer extends GameEvent {
    private final ColorType color;
    private final String playerName;
    private final SocketClientHandler socketClientHandler;

    public AddSocketPlayer(ColorType color, String playerName, SocketClientHandler socketClientHandler) {
        this.socketClientHandler = socketClientHandler;
        this.color = color;
        this.playerName = playerName;
    }

    public SocketClientHandler getSocketClientHandler() {
        return socketClientHandler;
    }

    public ColorType getColor() {
        return color;
    }

    public String getPlayerName() {
        return playerName;
    }
}
