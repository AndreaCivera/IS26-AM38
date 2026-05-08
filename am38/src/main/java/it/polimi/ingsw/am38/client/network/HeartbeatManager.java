package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class HeartbeatManager {

    private final GameContext gameContext;
    private final PingAction pingAction;
    private final Long timeoutMillis;
    private final Long playerInactiveMillis;

    private volatile long lastReceivedPong;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean connectionLost = new AtomicBoolean(false);

    public HeartbeatManager(PingAction pingAction, GameContext gameContext) {
        this.pingAction = pingAction;
        this.gameContext = gameContext;
        this.lastReceivedPong = System.currentTimeMillis();
        long tempTimeout;
        try {
            tempTimeout = new ConfigLoader("config.properties").getLong("network.client.ping.timeout");
        } catch (IOException e) {
            System.err.println("Failed to load config properties, using default timeout");
            tempTimeout = 5000;
        }
        this.timeoutMillis = tempTimeout;
        try {
            tempTimeout = new ConfigLoader("config.properties").getLong("network.client.inactive");
        } catch (IOException e) {
            System.err.println("Failed to load config properties, using default timeout");
            tempTimeout = 30000;
        }
        this.playerInactiveMillis = tempTimeout;
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Heartbeat-Thread");
            t.setDaemon(true);
            return t;
        });
    }

    public void start() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                long now = System.currentTimeMillis();

                pingAction.ping();

                if (now - lastReceivedPong > playerInactiveMillis) {
                    onConnectionLost();
                }

            } catch (Exception e) {
                System.err.println("Errore durante heartbeat: " + e.getMessage());
                onConnectionLost();
            }
        }, 0, timeoutMillis, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        scheduler.shutdown();
    }

    public void notifyServerAlive() {
        lastReceivedPong = System.currentTimeMillis();
    }

    public void notifyPong() {
        lastReceivedPong = System.currentTimeMillis();
    }

    private void onConnectionLost() {
        if (!connectionLost.compareAndSet(false, true)) {
            return;
        }

        System.err.println("Connessione persa con il server!");

        try {
            gameContext.connectionFailed();
        } finally {
            stop();
        }
    }
}