package it.polimi.ingsw.am38.network.core;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionRegistry {
    private final Map<Totem, IClientConnection> connections = new ConcurrentHashMap<>();

    public void register(Totem totem, IClientConnection connection) {
        connections.put(totem, connection);
    }

    public void unregister(Totem totem) {
        connections.remove(totem);
    }

    public IClientConnection getConnection(Totem totem) {
        return connections.get(totem);
    }
}
