package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

public class PlayerSession {

    private final Totem totem;

    private volatile IConnection connection;

    /*
     * true  = il player ha una nuova connessione tecnica,
     *         ma NON deve ancora ricevere i normali update di gioco.
     *
     * false = se non è disconnected, può ricevere i broadcast.
     */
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

    // =========================
    // HEARTBEAT / TIMEOUT
    // =========================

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

    public long getLastServerCallTime() {
        return lastServerCallTime;
    }

    public boolean isTimedOut(long now, long timeout) {
        return !disconnected && (now - lastClientMessageTime > timeout);
    }

    // =========================
    // STATO PLAYER
    // =========================

    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    public synchronized void setPlayerState(PlayerState playerState) {
        /*
         * Se è disconnesso davvero, non permettiamo di impostare stati normali.
         * L'unico stato coerente è DISCONNECTED.
         */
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

    /*
     * Questo metodo è quello che deve usare il ConnectionBroadcaster.
     *
     * true solo se:
     * - il player non è disconnesso;
     * - non è in attesa di riattivazione;
     * - ha una connessione valida;
     * - la connessione non è chiusa.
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

    /*
     * Utile quando vuoi mandare messaggi speciali al player anche se è pending.
     * Esempio: updatePlayerReconnected, snapshot di riconnessione, ecc.
     */
    public boolean hasOpenConnection() {
        IConnection conn = connection;

        if (conn == null || disconnected) {
            return false;
        }

        try {
            return !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }

    // =========================
    // DISCONNESSIONE
    // =========================

    public synchronized void closeSession() {
        if (disconnected) {
            return;
        }

        disconnected = true;
        reconnectionPending = false;
        playerState = PlayerState.DISCONNECTED;

        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (Exception e) {
            System.out.println("[SESSION] Error closing connection for "
                    + totem.getPlayerName() + ": " + e.getMessage());
        }

        lastClientMessageTime = 0;
        lastServerCallTime = 0;
    }

    /*
     * Da usare quando vuoi solo marcare la sessione come disconnessa.
     * Se vuoi anche chiudere fisicamente la connessione, usa closeSession().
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

    // =========================
    // RICONNESSIONE
    // =========================

    /*
     * Da chiamare quando il client ha ristabilito la connessione tecnica,
     * ma NON deve ancora ricevere i broadcast normali di gioco.
     *
     * Esempio:
     * - arriva nuovo socket / callback RMI;
     * - aggiorni la connection;
     * - sessione non più disconnected;
     * - ma reconnectionPending = true.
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

    /*
     * Da chiamare SOLO quando la TurnMachine decide che il player
     * può essere riattivato nel gioco.
     *
     * Nel tuo caso: durante CHOOSE_ACTION / fase SetPosition.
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

    /*
     * Setter generico, utile ma meno sicuro.
     * Per la riconnessione ti consiglio di usare beginReconnectionPending(...).
     */
    public synchronized void setConnection(IConnection connection) {
        this.connection = connection;
    }
}