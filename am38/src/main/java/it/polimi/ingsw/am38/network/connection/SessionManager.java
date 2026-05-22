package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private final ConcurrentHashMap<Totem, PlayerSession> sessions;

    public SessionManager() {
        this.sessions = new ConcurrentHashMap<>();
    }

    public boolean isConnected(Totem totemId) {
        return sessions.containsKey(totemId);
    }

    public int size() {
        return sessions.size();
    }

    public PlayerSession getPlayerSession(Totem totemId) {
        return sessions.get(totemId);
    }

    public IConnection getConnection(Totem totemId) {
        PlayerSession s = sessions.get(totemId);
        return (s != null) ? s.getConnection() : null;
    }

    public Collection<PlayerSession> getAllSessions() {
        return sessions.values();
    }

    public List<Totem> getAllTotems() {
        return new ArrayList<>(sessions.keySet());
    }

    public void addPlayer(Totem totemId, PlayerSession session) {
        sessions.put(totemId, session);
    }

    public void removePlayer(Totem totemId) {
        PlayerSession removed = sessions.remove(totemId);
        if (removed != null) {
            removed.closeSession();
        }
    }

    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        List<Totem> snapshot = new ArrayList<>(sessions.keySet());

        for (Totem t : snapshot) {
            if (t.getColor().equals(colorType) || t.getPlayerName().equals(playerName)) {
                return true;
            }
        }

        return false;
    }

    // =========================
    // GAME STATE
    // =========================

    public Integer readyToStartPlayers() {
        return (int) sessions.values().stream()
                .filter(s -> !s.isDisconnected())
                .filter(s -> s.getPlayerState() == PlayerState.READY_TO_PLAY)
                .count();
    }

    public void setPlayerState(Totem totemId, PlayerState playerState) {
        PlayerSession s = sessions.get(totemId);
        if (s != null && !s.isDisconnected()) {
            s.setPlayerState(playerState);
        }
    }

    public void setAllInGame() {
        List<PlayerSession> snapshot = new ArrayList<>(sessions.values());

        for (PlayerSession s : snapshot) {
            if (!s.isDisconnected()) {
                s.setPlayerState(PlayerState.IN_GAME);
                s.markClientAlive();
            }
        }
    }


    public List<PlayerInLobbyDTO> getPlayerStateMap() {
        List<PlayerInLobbyDTO> list = new ArrayList<>();

        List<Map.Entry<Totem, PlayerSession>> snapshot =
                new ArrayList<>(sessions.entrySet());

        for (Map.Entry<Totem, PlayerSession> entry : snapshot) {
            PlayerSession session = entry.getValue();

            if (session != null) {
                list.add(new PlayerInLobbyDTO(
                        new TotemDTO(entry.getKey()),
                        session.getPlayerState()
                ));
            }
        }
        return list;
    }

    public void makePlayerDisconnected(Totem totemId) {
        PlayerSession s = sessions.get(totemId);
        s.closeSession();
    }

    public Boolean isLobbyAlive() {
        for (PlayerSession s : sessions.values()) {
            if (!s.isDisconnected()) {
                return true;
            }
        }
        return false;
    }
}