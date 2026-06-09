package it.polimi.ingsw.am38.client.network.ping;

import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages periodic ping messages to a server and detects connection loss.
 *
 * <p>The manager schedules a recurring task that invokes a provided {@code PingAction}
 * and checks whether a recent "pong" (or other keep-alive indication) has been received
 * from the server. If the server becomes unresponsive for longer than the configured
 * inactive interval, the manager will notify the provided {@link IView} about the
 * socket connection error and stop itself.</p>
 *
 * <p>Thread-safety: {@link #start()} and {@link #stop()} are synchronized. Internal
 * state is guarded by atomic variables and a volatile timestamp to allow safe
 * access from the scheduled heartbeat thread.</p>
 */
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

    /**
     * Start the heartbeat manager.
     *
     * <p>This method schedules a single-threaded periodic task that sends a ping via
     * the configured {@link PingAction} and checks the timestamp of the last received
     * pong to detect connection loss. Calling {@code start()} when the manager is
     * already running has no effect.</p>
     */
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
            if (!running.get()) {
                return;
            }

            try {
                long now = System.currentTimeMillis();

                pingAction.ping();

                if (now - lastReceivedPong > playerInactiveMillis) {
                    onConnectionLost();
                }

            } catch (Exception e) {
                if (running.get()) {
                    System.err.println("Error during heartbeat: " + e.getMessage());
                    onConnectionLost();
                }
            }
        }, 0, timeoutMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * Stop the heartbeat manager and shut down internal scheduling resources.
     *
     * <p>This method cancels the scheduled heartbeat task (if any) and attempts to
     * shut down the scheduler. It is safe to call multiple times.</p>
     */
    public synchronized void stop() {
        if (!running.getAndSet(false)) {
            return;
        }

        if (heartbeatTask != null) {
            heartbeatTask.cancel(true);
            heartbeatTask = null;
        }

        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    /**
     * Notify the manager that the server is alive.
     *
     * <p>Updates the internal timestamp used to determine whether the server has
     * become unresponsive. This method can be called when any keep-alive message is
     * received from the server.</p>
     */
    public void notifyServerAlive() {
        lastReceivedPong = System.currentTimeMillis();
    }

    /**
     * Notify the manager that a pong reply was received from the server.
     *
     * <p>This resets the last-received timestamp so the connection will not be
     * considered lost while the server is responsive.</p>
     */
    public void notifyPong() {
        lastReceivedPong = System.currentTimeMillis();
    }

    /**
     * Internal handler invoked when the connection is considered lost.
     *
     * <p>This method performs an atomic check to ensure the connection-lost
     * notification is delivered only once, logs an error message, notifies the view
     * via {@link IView#onSocketConnectionError()}, and then stops the manager.</p>
     */
    private void onConnectionLost() {
        if (!connectionLost.compareAndSet(false, true)) {
            return;
        }

        System.err.println("Connection lost with the server!");

        try {
            view.onSocketConnectionError();
        } finally {
            stop();
        }
        try {
            view.onRmiConnectionError();
        } finally {
            stop();
        }
    }
}