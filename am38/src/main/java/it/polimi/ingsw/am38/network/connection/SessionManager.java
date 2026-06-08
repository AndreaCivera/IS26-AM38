package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.DTO.PlayerInLobbyDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages player sessions on the server.
 *
 * <p>This class maintains a thread-safe map of {@link Totem} to {@link PlayerSession}
 * instances. It exposes helper methods to query connection state, manipulate session
 * entries, and collect aggregated information about players in the lobby or game.</p>
 */
public class SessionManager {

    private final ConcurrentHashMap<Totem, PlayerSession> sessions;

    /**
     * Constructs an empty SessionManager.
     */
    public SessionManager() {
        this.sessions = new ConcurrentHashMap<>();
    }

    /**
     * Returns whether the player identified by the given totem is currently connected
     * and able to receive game updates.
     *
     * @param totemId the player's totem identifier
     * @return true if connected and able to receive updates, false otherwise
     */
    public boolean isConnected(Totem totemId) {
        PlayerSession session = sessions.get(totemId);

        if (session == null) {
            return false;
        }

        return session.canReceiveGameUpdates();
    }

    /**
     * Returns the number of sessions currently managed.
     *
     * @return the session count
     */
    public int size() {
        return sessions.size();
    }

    /**
     * Retrieves the {@link PlayerSession} associated with the given totem.
     *
     * @param totemId the player's totem identifier
     * @return the PlayerSession or {@code null} if not found or if {@code totemId} is null
     */
    public PlayerSession getPlayerSession(Totem totemId) {
        if (totemId == null) {
            return null;
        }

        return sessions.get(totemId);
    }

    /**
     * Returns the {@link IConnection} associated with the given totem, or {@code null}
     * if no session exists.
     *
     * @param totemId the player's totem identifier
     * @return the connection or {@code null}
     */
    public IConnection getConnection(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return null;
        }

        return session.getConnection();
    }

    /**
     * Returns a collection view of all {@link PlayerSession} instances managed by this
     * SessionManager.
     *
     * @return collection of all sessions
     */
    public Collection<PlayerSession> getAllSessions() {
        return sessions.values();
    }

    /**
     * Returns a snapshot list of all totems currently present in the manager.
     *
     * @return list of totems
     */
    public List<Totem> getAllTotems() {
        return new ArrayList<>(sessions.keySet());
    }

    /**
     * Adds a player session mapped to the provided totem.
     *
     * @param totemId the player's totem identifier
     * @param session the PlayerSession to add
     */
    public void addPlayer(Totem totemId, PlayerSession session) {
        if (totemId == null || session == null) {
            return;
        }

        sessions.put(totemId, session);
    }

    /**
     * Removes the player session associated with the provided totem.
     *
     * @param totemId the player's totem identifier
     */
    public void removePlayer(Totem totemId) {
        if (totemId == null) {
            return;
        }

        sessions.remove(totemId);
    }

    /**
     * Checks whether a given color or player name is already chosen by an existing totem.
     *
     * @param colorType  the color to check
     * @param playerName the player name to check
     * @return true if either the color or the name is already used, false otherwise
     */
    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        List<Totem> snapshot = new ArrayList<>(sessions.keySet());

        for (Totem t : snapshot) {
            if (t == null) {
                continue;
            }

            boolean sameColor = t.getColor().equals(colorType);
            boolean sameName = t.getPlayerName().equals(playerName);

            if (sameColor || sameName) {
                return true;
            }
        }

        return false;
    }

    /**
     * Returns the number of players who are ready to start the game (not disconnected
     * and in {@link PlayerState#READY_TO_PLAY}).
     *
     * @return number of ready players
     */
    public Integer readyToStartPlayers() {
        return (int) sessions.values().stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isDisconnected())
                .filter(s -> s.getPlayerState() == PlayerState.READY_TO_PLAY)
                .count();
    }

    /**
     * Sets the player state for the session identified by {@code totemId} if the session
     * exists and is not disconnected.
     *
     * @param totemId     the player's totem identifier
     * @param playerState the new player state
     */
    public void setPlayerState(Totem totemId, PlayerState playerState) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null || playerState == null) {
            return;
        }

        if (!session.isDisconnected()) {
            session.setPlayerState(playerState);
        }
    }

    /**
     * Sets all active (non-disconnected) sessions to {@link PlayerState#IN_GAME} and
     * marks them as alive (updates client heartbeat timestamp).
     */
    public void setAllInGame() {
        List<PlayerSession> snapshot = new ArrayList<>(sessions.values());

        for (PlayerSession session : snapshot) {
            if (session == null) {
                continue;
            }

            if (!session.isDisconnected()) {
                session.setPlayerState(PlayerState.IN_GAME);
                session.markClientAlive();
            }
        }
    }

    /**
     * Returns a list of {@link PlayerInLobbyDTO} representing the current player states
     * for all sessions. The returned list is a snapshot and safe to iterate.
     *
     * @return list of PlayerInLobbyDTO describing players in the lobby
     */
    public List<PlayerInLobbyDTO> getPlayerStateMap() {
        List<PlayerInLobbyDTO> list = new ArrayList<>();

        List<Map.Entry<Totem, PlayerSession>> snapshot =
                new ArrayList<>(sessions.entrySet());

        for (Map.Entry<Totem, PlayerSession> entry : snapshot) {
            Totem totem = entry.getKey();
            PlayerSession session = entry.getValue();

            if (totem == null || session == null) {
                continue;
            }

            list.add(new PlayerInLobbyDTO(
                    new TotemDTO(totem),
                    session.getPlayerState()
            ));
        }

        return list;
    }

    /**
     * Marks the player identified by {@code totemId} as disconnected and closes the session.
     *
     * @param totemId the player's totem identifier
     */
    public void makePlayerDisconnected(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return;
        }

        session.closeSession();
    }

    /**
     * Returns whether the lobby should be considered alive. The lobby is considered alive
     * if at least one session is not disconnected or has a reconnection pending.
     *
     * @return true if the lobby is alive, false otherwise
     */
    public Boolean isLobbyAlive() {
        for (PlayerSession session : sessions.values()) {
            if (session == null) {
                continue;
            }

            if (!session.isDisconnected() || session.isReconnectionPending()) {
                return true;
            }
        }

        return false;
    }
}