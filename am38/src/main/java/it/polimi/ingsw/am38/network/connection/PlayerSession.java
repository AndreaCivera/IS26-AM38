package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

public class PlayerSession {

    private final Totem totem;

    private volatile IConnection connection;
    private volatile boolean reconnectionPending = false;

    private volatile long lastClientMessageTime;
    private volatile long lastServerCallTime;

    private volatile boolean disconnected = false;

    private PlayerState playerState;

    public PlayerSession(Totem totem, IConnection connection) {
        this.totem = totem;
        this.connection = connection;

        long now = System.currentTimeMillis();
        this.lastClientMessageTime = now;
        this.lastServerCallTime = now;

        this.playerState = PlayerState.WAITING_FOR_PLAY;
    }

    public Totem getTotem() {
        return totem;
    }

    public IConnection getConnection() {
        return connection;
    }

    public void markClientAlive() {
        if (!disconnected) {
            lastClientMessageTime = System.currentTimeMillis();
        }
        updatePong();
    }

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

    public void markServerCallSuccess() {
        if (!disconnected) {
            lastServerCallTime = System.currentTimeMillis();
        }
    }

    public long getLastClientMessageTime() {
        return lastClientMessageTime;
    }

    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    public synchronized void setPlayerState(PlayerState playerState) {
        if (disconnected && playerState != PlayerState.DISCONNECTED) {
            return;
        }

        this.playerState = playerState;
    }

    public boolean isDisconnected() {
        return disconnected;
    }

    public boolean isReconnectionPending() {
        return reconnectionPending;
    }

    public synchronized void setReconnectionPending(boolean reconnectionPending) {
        this.reconnectionPending = reconnectionPending;
    }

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

    public synchronized void beginReconnectionPending(IConnection newConnection) {
        this.connection = newConnection;

        this.disconnected = false;
        this.reconnectionPending = true;

        long now = System.currentTimeMillis();
        this.lastClientMessageTime = now;
        this.lastServerCallTime = now;

        this.playerState = PlayerState.WAITING_RECONNECTION;
    }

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

    public synchronized void setConnection(IConnection connection) {
        this.connection = connection;
    }
}