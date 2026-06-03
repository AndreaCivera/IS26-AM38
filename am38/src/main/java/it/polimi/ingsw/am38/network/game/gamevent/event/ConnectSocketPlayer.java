package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.network.server.SocketClientHandler;

public class ConnectSocketPlayer extends GameEvent {
    private final SocketClientHandler socketClientHandler;

    public ConnectSocketPlayer(SocketClientHandler socketClientHandler) {
        this.socketClientHandler = socketClientHandler;
    }

    public SocketClientHandler getSocketClientHandler() {
        return socketClientHandler;
    }
}
