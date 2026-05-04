package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.network.server.RmiClientHandler;

public class ConnectRmiPlayer extends GameEvent {
    private final RmiClientHandler handler;

    public ConnectRmiPlayer(RmiClientHandler handler) {
        this.handler = handler;
    }

    public RmiClientHandler getHandler() {
        return handler;
    }
}
