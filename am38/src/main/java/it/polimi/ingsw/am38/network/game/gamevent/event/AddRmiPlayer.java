package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.server.RmiClientHandler;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;

public class AddRmiPlayer extends GameEvent {
    private final String playerName;
    private final RmiClientHandler rmiClientHandler;
    private final ColorType color;
    private final Callback callback;


    public AddRmiPlayer(String playerName, RmiClientHandler rmiClientHandler, ColorType color, Callback callback) {
        this.callback = callback;
        this.color = color;
        this.playerName = playerName;
        this.rmiClientHandler = rmiClientHandler;
    }

    public ColorType getColor() {
        return color;
    }
    public String getPlayerName() {
        return playerName;
    }
    public RmiClientHandler getRmiClientHandler() {
        return rmiClientHandler;
    }
    public Callback getCallback() {
        return callback;
    }
}
