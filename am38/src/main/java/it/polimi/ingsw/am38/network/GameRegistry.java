package it.polimi.ingsw.am38.network;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameRegistry {
    private final ConcurrentHashMap<String, SessionManager> games = new ConcurrentHashMap<>();

    public String createGame() {
        String gameId = UUID.randomUUID().toString();
        games.put(gameId, new SessionManager());
        return gameId;
    }

    public SessionManager getGame(String gameId) {
        return games.get(gameId);
    }

    public SessionManager getOrCreate(String gameId) {
        return games.computeIfAbsent(gameId, id -> new SessionManager());
    }

    public void removeGame(String gameId) {
        //TODO prima di chiudere il game, salvo i dati della partita nel database se la partita è finita
        games.remove(gameId);
    }
}