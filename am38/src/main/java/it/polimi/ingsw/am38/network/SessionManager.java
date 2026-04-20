package it.polimi.ingsw.am38.network;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.update.IConnection;

import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {
    private final ConcurrentHashMap<Totem, IConnection> sessions = new ConcurrentHashMap<>();

    public boolean isConnected(Totem totemId) {
        return sessions.containsKey(totemId);
    }

    public void addPlayer(Totem totemId, IConnection connection) {
        sessions.put(totemId, connection);
    }

    public void removePlayer(Totem totemId) {
        IConnection c = sessions.remove(totemId);
        if (c != null) c.close();
    }

    public IConnection getConnection(Totem totemId) {
        return sessions.get(totemId);
    }

    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        return sessions.keySet().stream()
                    .anyMatch(totem -> totem.getColor().equals(colorType) || totem.getPlayerName().equals(playerName));
    }
}