package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;

public class PlayerSession {

    private final Totem totem;
    private final IConnection connection;

    private volatile long lastClientMessageTime;
    private volatile long lastServerCallTime;

    private PlayerState playerState;

    // Flag per evitare doppie chiusure / azioni concorrenti
    private volatile boolean disconnected = false;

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
    // TIMESTAMP (lock-free)
    // =========================

    public void markClientAlive() {
        if (!disconnected) {
            lastClientMessageTime = System.currentTimeMillis();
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

    public boolean isTimedOut(long now, long timeout) {
        return !disconnected && (now - lastClientMessageTime > timeout);
    }

    // =========================
    // STATO (sincronizzato)
    // =========================

    public synchronized PlayerState getPlayerState() {
        return playerState;
    }

    public synchronized void setPlayerState(PlayerState playerState) {
        if (!disconnected) {
            this.playerState = playerState;
        }
    }

    // =========================
    // GESTIONE DISCONNESSIONE
    // =========================

    public boolean isDisconnected() {
        return disconnected;
    }

    public synchronized void closeSession() {
        // Idempotenza: eseguito una sola volta
        if (disconnected) {
            return;
        }

        disconnected = true;
        playerState = PlayerState.DISCONNECTED;

        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (Exception e) {
            // Evita che un errore rompa il thread chiamante
            e.printStackTrace();
        }

        lastClientMessageTime = 0;
        lastServerCallTime = 0;
    }
}