package it.polimi.ingsw.am38.client.network.ping;

import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.network.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class HeartbeatManager {

    private final IView view;
    private final PingAction pingAction;
    private final Long timeoutMillis;
    private final Long playerInactiveMillis;

    private volatile long lastReceivedPong;

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> heartbeatTask;

    private final AtomicBoolean connectionLost = new AtomicBoolean(false);
    private final AtomicBoolean running = new AtomicBoolean(false);

    public HeartbeatManager(PingAction pingAction, IView view) {
        this.pingAction = pingAction;
        this.view = view;
        this.lastReceivedPong = System.currentTimeMillis();

        long tempTimeout;
        try {
            tempTimeout = new ConfigLoader("config.properties")
                    .getLong("network.client.ping.timeout");
        } catch (IOException e) {
            System.err.println("Failed to load config properties, using default timeout");
            tempTimeout = 5000;
        }
        this.timeoutMillis = tempTimeout;

        try {
            tempTimeout = new ConfigLoader("config.properties")
                    .getLong("network.client.inactive");
        } catch (IOException e) {
            System.err.println("Failed to load config properties, using default inactive timeout");
            tempTimeout = 30000;
        }
        this.playerInactiveMillis = tempTimeout;
    }

    public synchronized void start() {

        if (running.get()) {
            return;
        }

        if (scheduler == null || scheduler.isShutdown() || scheduler.isTerminated()) {
            scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "Heartbeat-Thread");
                t.setDaemon(true);
                return t;
            });
        }

        lastReceivedPong = System.currentTimeMillis();
        connectionLost.set(false);
        running.set(true);

        heartbeatTask = scheduler.scheduleWithFixedDelay(() -> {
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

    public synchronized void stop() {

        running.set(false);

        if (heartbeatTask != null) {
            heartbeatTask.cancel(false);
            heartbeatTask = null;
        }

        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    public void notifyServerAlive() {
        lastReceivedPong = System.currentTimeMillis();
    }

    public void notifyPong() {
        lastReceivedPong = System.currentTimeMillis();
    }

    public boolean isRunning() {
        return running.get();
    }

    private void onConnectionLost() {
        if (!connectionLost.compareAndSet(false, true)) {
            return;
        }

        System.err.println("Connessione persa con il server!");

        try {
            view.onSocketConnectionError();
        } finally {
            stop();
        }
    }
}