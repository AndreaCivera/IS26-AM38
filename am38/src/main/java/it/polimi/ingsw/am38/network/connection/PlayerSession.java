package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

/**
 * Represents a player's session on the server.
 *
 * <p>This class stores the connection and state information for a single player
 * (identified by a {@link Totem}). It provides thread-safe methods to update
 * session timestamps, manage reconnection lifecycle, and check whether this
 * session can currently receive game updates.</p>
 */
public class PlayerSession {

    private final Totem totem;

    private volatile IConnection connection;
    private volatile boolean reconnectionPending = false;

    private volatile long lastClientMessageTime;
    private volatile long lastServerCallTime;

    private volatile boolean disconnected = false;

    private PlayerState playerState;

    /**
     * Creates a new PlayerSession for the given totem and initial connection.
     * Initializes heartbeat timestamps and sets the initial player state to
     * {@link PlayerState#WAITING_FOR_PLAY}.
     *
     * @param totem the player's totem identifying the player
     * @param connection the initial connection associated with the session
     */
    public PlayerSession(Totem totem, IConnection connection) {
        this.totem = totem;
        this.connection = connection;

        long now = System.currentTimeMillis();
        this.lastClientMessageTime = now;
        this.lastServerCallTime = now;

        this.playerState = PlayerState.WAITING_FOR_PLAY;
    }

    /**
     * Returns the totem identifying this session's player.
     *
     * @return the {@link Totem} for this session
     */
    public Totem getTotem() {
        return totem;
    }

    /**
     * Returns the current {@link IConnection} associated with this session.
     *
     * @return the current connection, or {@code null} if none
     */
    public IConnection getConnection() {
        return connection;
    }

    /**
     * Updates the last client message timestamp to indicate the client is alive.
     * Also sends a pong to the client to keep the connection active.
     */
    public void markClientAlive() {
        if (!disconnected) {
            lastClientMessageTime = System.currentTimeMillis();
        }
        updatePong();
    }

    /**
     * Sends a pong/update to the client if the connection is open.
     *
     * <p>If sending the pong fails, the session is closed.</p>
     */
    public void updatePong() {
        IConnection conn = connection;

        if (conn == null || disconnected) {
            return;
        }

        try {
            if (!conn.isClosed()) {
                conn.updatePong();
            }
        } catch (Exception e) {
            System.out.println("[SESSION] Error sending pong to "
                    + totem.getPlayerName() + ": " + e.getMessage());
            closeSession();
        }
    }

    /**
     * Updates the last-server-call timestamp after a successful call to the client.
     */
    public void markServerCallSuccess() {
        if (!disconnected) {
            lastServerCallTime = System.currentTimeMillis();
        }
    }

    /**
     * Returns the timestamp of the last message received from the client.
     *
     * @return epoch millis of the last client message
     */
    public long getLastClientMessageTime() {
        return lastClientMessageTime;
    }

    /**
     * Returns the current player state.
     *
     * @return the {@link PlayerState} of this session
     */
    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    /**
     * Sets the player state. If the session is disconnected, the state cannot be
     * changed to anything other than {@link PlayerState#DISCONNECTED}.
     *
     * @param playerState the new player state
     */
    public synchronized void setPlayerState(PlayerState playerState) {
        if (disconnected && playerState != PlayerState.DISCONNECTED) {
            return;
        }

        this.playerState = playerState;
    }

    /**
     * Returns whether the session is currently marked as disconnected.
     *
     * @return true if disconnected, false otherwise
     */
    public boolean isDisconnected() {
        return disconnected;
    }

    /**
     * Returns whether a reconnection is pending for this session.
     *
     * @return true if reconnection is pending, false otherwise
     */
    public boolean isReconnectionPending() {
        return reconnectionPending;
    }

    /**
     * Marks or unmarks that a reconnection is pending for this session.
     *
     * @param reconnectionPending true to mark reconnection pending, false otherwise
     */
    public synchronized void setReconnectionPending(boolean reconnectionPending) {
        this.reconnectionPending = reconnectionPending;
    }

    /**
     * Checks whether this session can currently receive game updates.
     *
     * <p>Returns false when the session is disconnected, when a reconnection is pending,
     * or when the underlying connection is null/closed.</p>
     *
     * @return true if the session can receive updates, false otherwise
     */
    public boolean canReceiveGameUpdates() {
        IConnection conn = connection;

        if (disconnected || reconnectionPending) {
            return false;
        }

        if (conn == null) {
            return false;
        }

        try {
            return !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Closes the session and marks it as disconnected. This clears the connection
     * reference and resets timestamps and state.
     */
    public synchronized void closeSession() {
        if (disconnected) {
            return;
        }

        disconnected = true;
        reconnectionPending = false;
        playerState = PlayerState.DISCONNECTED;

        try {
            if (connection != null && !connection.isClosed()) {
                connection = null;
            }
        } catch (Exception e) {
            System.out.println("[SESSION] Error closing connection for "
                    + totem.getPlayerName() + ": " + e.getMessage());
        }

        lastClientMessageTime = 0;
        lastServerCallTime = 0;
    }

    /**
     * Sets the disconnected flag. If toggled to true the session is reset to the
     * disconnected state; if toggled to false timestamps are refreshed.
     *
     * @param disconnected true to mark disconnected, false to mark connected
     */
    public synchronized void setDisconnected(boolean disconnected) {
        this.disconnected = disconnected;

        if (disconnected) {
            this.reconnectionPending = false;
            this.playerState = PlayerState.DISCONNECTED;
            this.lastClientMessageTime = 0;
            this.lastServerCallTime = 0;
        } else {
            long now = System.currentTimeMillis();
            this.lastClientMessageTime = now;
            this.lastServerCallTime = now;
        }
    }

    /**
     * Begins a reconnection phase using the provided new connection.
     * Sets the state to {@link PlayerState#WAITING_RECONNECTION} and refreshes timestamps.
     *
     * @param newConnection the connection instance that will be used for reconnection
     */
    public synchronized void beginReconnectionPending(IConnection newConnection) {
        this.connection = newConnection;

        this.disconnected = false;
        this.reconnectionPending = true;

        long now = System.currentTimeMillis();
        this.lastClientMessageTime = now;
        this.lastServerCallTime = now;

        this.playerState = PlayerState.WAITING_RECONNECTION;
    }

    /**
     * Completes the reconnection process and activates the player in-game.
     * If the session is disconnected the method returns without changes.
     */
    public synchronized void activateAfterReconnection() {
        if (disconnected) {
            return;
        }

        System.out.println("Activating Player");

        this.reconnectionPending = false;
        this.playerState = PlayerState.IN_GAME;

        long now = System.currentTimeMillis();
        this.lastClientMessageTime = now;
        this.lastServerCallTime = now;
    }

    /**
     * Replaces the underlying connection reference for this session.
     *
     * @param connection the new {@link IConnection} to associate with the session
     */
    public synchronized void setConnection(IConnection connection) {
        this.connection = connection;
    }
}