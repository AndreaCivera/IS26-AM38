package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

/**
 * Represents the server-side session of a player.
 *
 * <p>A session stores the player's {@link Totem}, the current client connection,
 * heartbeat timestamps, player state, disconnection status and reconnection status.
 * It also provides methods to update the session lifecycle and to determine whether
 * the player can currently receive game updates.</p>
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
     * Creates a new player session with the specified totem and connection.
     *
     * <p>The heartbeat timestamps are initialized to the current time and the initial
     * player state is set to {@link PlayerState#WAITING_FOR_PLAY}.</p>
     *
     * @param totem the totem identifying the player associated with this session
     * @param connection the initial connection associated with the player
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
     * Returns the totem identifying the player associated with this session.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }

    /**
     * Returns the current connection associated with this session.
     *
     * @return the current connection, or {@code null} if no connection is available
     */
    public IConnection getConnection() {
        return connection;
    }

    /**
     * Marks the client as alive by updating the timestamp of the last received
     * client message, if the session is not disconnected.
     *
     * <p>After updating the timestamp, a pong update is sent to the client.</p>
     */
    public void markClientAlive() {
        if (!disconnected) {
            lastClientMessageTime = System.currentTimeMillis();
        }
        updatePong();
    }

    /**
     * Sends a pong update to the client through the current connection.
     *
     * <p>If the connection is {@code null}, the session is disconnected, or the
     * connection is closed, no update is sent. If an error occurs while sending the
     * pong, the session is closed.</p>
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
     * Updates the timestamp of the last successful server call.
     *
     * <p>The timestamp is updated only if the session is not disconnected.</p>
     */
    public void markServerCallSuccess() {
        if (!disconnected) {
            lastServerCallTime = System.currentTimeMillis();
        }
    }

    /**
     * Returns the timestamp of the last message received from the client.
     *
     * @return the timestamp, in epoch milliseconds, of the last client message
     */
    public long getLastClientMessageTime() {
        return lastClientMessageTime;
    }

    /**
     * Returns the current state of the player associated with this session.
     *
     * @return the current player state
     */
    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    /**
     * Sets the current state of the player associated with this session.
     *
     * <p>If the session is disconnected, the state can only be set to
     * {@link PlayerState#DISCONNECTED}. Any other state transition is ignored.</p>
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
     * Indicates whether this session is currently marked as disconnected.
     *
     * @return {@code true} if the session is disconnected, {@code false} otherwise
     */
    public boolean isDisconnected() {
        return disconnected;
    }

    /**
     * Indicates whether this session is waiting for reconnection activation.
     *
     * @return {@code true} if a reconnection is pending, {@code false} otherwise
     */
    public boolean isReconnectionPending() {
        return reconnectionPending;
    }

    /**
     * Sets whether this session is waiting for reconnection activation.
     *
     * @param reconnectionPending {@code true} to mark a pending reconnection,
     *                            {@code false} otherwise
     */
    public synchronized void setReconnectionPending(boolean reconnectionPending) {
        this.reconnectionPending = reconnectionPending;
    }

    /**
     * Indicates whether this session can currently receive game updates.
     *
     * <p>A session cannot receive updates if it is disconnected, if a reconnection
     * is pending, if no connection is available, or if the connection is closed.</p>
     *
     * @return {@code true} if game updates can be sent to this session,
     *         {@code false} otherwise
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
     * Marks this session as closed and disconnected.
     *
     * <p>The session state is set to {@link PlayerState#DISCONNECTED}, any pending
     * reconnection is cleared, heartbeat timestamps are reset, and any associated
     * connection reference is cleared and closed via {@link IConnection#close()}.</p>
     */
    public synchronized void closeSession() {
        if (disconnected) {
            return;
        }

        disconnected = true;
        reconnectionPending = false;
        playerState = PlayerState.DISCONNECTED;

        IConnection conn = connection;
        connection = null;

        try {
            if (conn != null) {
                conn.close();
            }
        } catch (Exception e) {
            System.out.println("[SESSION] Error closing connection for "
                    + totem.getPlayerName() + ": " + e.getMessage());
        }

        lastClientMessageTime = 0;
        lastServerCallTime = 0;
    }

    /**
     * Updates the disconnected status of this session.
     *
     * <p>When the session is marked as disconnected, the player state is set to
     * {@link PlayerState#DISCONNECTED}, pending reconnection is cleared and heartbeat
     * timestamps are reset. When the session is marked as connected, heartbeat
     * timestamps are refreshed to the current time.</p>
     *
     * @param disconnected {@code true} to mark the session as disconnected,
     *                     {@code false} to mark it as connected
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
     * Starts the reconnection process using a new connection.
     *
     * <p>The session is marked as connected but waiting for reconnection activation.
     * Heartbeat timestamps are refreshed and the player state is set to
     * {@link PlayerState#WAITING_RECONNECTION}.</p>
     *
     * @param newConnection the new connection to associate with this session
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
     * Completes the reconnection process and marks the player as active in the game.
     *
     * <p>If the session is disconnected, no change is applied. Otherwise, the pending
     * reconnection flag is cleared, the player state is set to {@link PlayerState#IN_GAME}
     * and heartbeat timestamps are refreshed.</p>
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
     * Replaces the connection associated with this session.
     *
     * @param connection the new connection to associate with this session
     */
    public synchronized void setConnection(IConnection connection) {
        this.connection = connection;
    }
}