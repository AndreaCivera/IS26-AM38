package it.polimi.ingsw.am38.client.network;

import it.polimi.ingsw.am38.client.GameContext;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class HeartbeatManager {

    private final GameContext gameContext;
    private final PingAction pingAction;

    private static final long timeoutNanos;
    private static final long pingIntervalSeconds = 5;

    static {
        try {
            long timeoutMillis = new ConfigLoader("config.properties")
                    .getLong("network.client.ping.timeout");

            timeoutNanos = TimeUnit.MILLISECONDS.toNanos(timeoutMillis);

        } catch (IOException e) {
            throw new RuntimeException("Errore nel caricamento configurazione heartbeat", e);
        }
    }

    private volatile long lastReceivedPong;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean connectionLost = new AtomicBoolean(false);

    public HeartbeatManager(PingAction pingAction, GameContext gameContext) {
        this.pingAction = pingAction;
        this.gameContext = gameContext;
        this.lastReceivedPong = System.nanoTime();
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "Heartbeat-Thread");
            t.setDaemon(true);
            return t;
        });
    }

    public void start() {
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                long now = System.nanoTime();

                // 1. Controllo timeout prima del ping
                if (now - lastReceivedPong > timeoutNanos) {
                    onConnectionLost();
                    return;
                }

                // 2. Invio ping
                pingAction.ping();

            } catch (Exception e) {
                System.err.println("Errore durante heartbeat: " + e.getMessage());
                onConnectionLost();
            }
        }, 0, pingIntervalSeconds, TimeUnit.SECONDS);
    }

    public void stop() {
        scheduler.shutdown();
    }

    public void notifyServerAlive() {
        lastReceivedPong = System.nanoTime();
    }

    public void notifyPong() {
        lastReceivedPong = System.nanoTime();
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