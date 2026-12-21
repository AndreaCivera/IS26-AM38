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
 * Manages the player sessions registered on the server.
 *
 * <p>This class stores the association between each player's {@link Totem} and the
 * corresponding {@link PlayerSession}. It provides methods to retrieve sessions and
 * connections, update player states, check lobby status and collect information about
 * the players currently known by the server.</p>
 */
public class SessionManager {

    private final ConcurrentHashMap<Totem, PlayerSession> sessions;

    /**
     * Creates an empty session manager.
     */
    public SessionManager() {
        this.sessions = new ConcurrentHashMap<>();
    }

    /**
     * Indicates whether the player identified by the specified totem is connected and
     * able to receive game updates.
     *
     * @param totemId the totem identifying the player
     * @return {@code true} if the player has an active session that can receive game
     *         updates, {@code false} otherwise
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
     * @return the number of registered sessions
     */
    public int size() {
        return sessions.size();
    }

    /**
     * Returns the session associated with the specified totem.
     *
     * @param totemId the totem identifying the player
     * @return the associated player session, or {@code null} if no matching session
     *         exists or if {@code totemId} is {@code null}
     */
    public PlayerSession getPlayerSession(Totem totemId) {
        if (totemId == null) {
            return null;
        }

        return sessions.get(totemId);
    }

    /**
     * Returns the connection associated with the specified player.
     *
     * @param totemId the totem identifying the player
     * @return the player's connection, or {@code null} if no matching session exists
     */
    public IConnection getConnection(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return null;
        }

        return session.getConnection();
    }

    /**
     * Returns a collection view of all sessions managed by this session manager.
     *
     * @return a collection containing all registered player sessions
     */
    public Collection<PlayerSession> getAllSessions() {
        return sessions.values();
    }

    /**
     * Returns a snapshot list of all totems currently registered.
     *
     * @return a list containing all registered player totems
     */
    public List<Totem> getAllTotems() {
        return new ArrayList<>(sessions.keySet());
    }

    /**
     * Adds or replaces the session associated with the specified totem.
     *
     * <p>If either parameter is {@code null}, no session is added.</p>
     *
     * @param totemId the totem identifying the player
     * @param session the session to associate with the player
     */
    public void addPlayer(Totem totemId, PlayerSession session) {
        if (totemId == null || session == null) {
            return;
        }

        sessions.put(totemId, session);
    }

    /**
     * Removes the session associated with the specified totem.
     *
     * <p>If {@code totemId} is {@code null}, no session is removed.</p>
     *
     * @param totemId the totem identifying the player to remove
     */
    public void removePlayer(Totem totemId) {
        if (totemId == null) {
            return;
        }

        sessions.remove(totemId);
    }

    /**
     * Indicates whether the specified color or player name has already been chosen by
     * another registered totem.
     *
     * @param colorType the color to check
     * @param playerName the player name to check
     * @return {@code true} if either the color or the player name is already used,
     *         {@code false} otherwise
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
     * Returns the number of players that are ready to start the game.
     *
     * <p>Only sessions that are not disconnected and whose state is
     * {@link PlayerState#READY_TO_PLAY} are counted.</p>
     *
     * @return the number of players ready to start
     */
    public Integer readyToStartPlayers() {
        return (int) sessions.values().stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isDisconnected())
                .filter(s -> s.getPlayerState() == PlayerState.READY_TO_PLAY)
                .count();
    }

    /**
     * Sets the state of the player identified by the specified totem.
     *
     * <p>The state is updated only if the session exists, the new state is not
     * {@code null} and the session is not disconnected.</p>
     *
     * @param totemId the totem identifying the player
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
     * Sets all non-disconnected sessions to the in-game state.
     *
     * <p>For each active session, the player state is set to {@link PlayerState#IN_GAME}
     * and {@link PlayerSession#markClientAlive()} is invoked.</p>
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
     * Returns a snapshot of the current lobby player states.
     *
     * <p>Each element contains the player's totem DTO and the current state of the
     * corresponding session.</p>
     *
     * @return a list describing the players currently registered in the lobby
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
     * Marks the session associated with the specified totem as disconnected.
     *
     * <p>If no matching session exists, no action is performed.</p>
     *
     * @param totemId the totem identifying the player to disconnect
     */
    public void makePlayerDisconnected(Totem totemId) {
        PlayerSession session = getPlayerSession(totemId);

        if (session == null) {
            return;
        }

        session.closeSession();
    }

    /**
     * Indicates whether the lobby is still alive.
     *
     * <p>The lobby is considered alive if at least one session is not disconnected or
     * has a pending reconnection.</p>
     *
     * @return {@code true} if the lobby is alive, {@code false} otherwise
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