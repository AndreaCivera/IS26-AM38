package it.polimi.ingsw.am38.client.network.ping;

import it.polimi.ingsw.am38.client.network.connection.ConnectionProtocol;
import it.polimi.ingsw.am38.client.network.handlemessage.IView;
import it.polimi.ingsw.am38.utlis.ConfigLoader;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages heartbeat communication with the server.
 *
 * <p>This class periodically sends ping messages through the configured
 * {@link PingAction} and monitors the timestamp of the last received server response.
 * If the server remains inactive for longer than the configured timeout, the manager
 * considers the connection lost and notifies the view.</p>
 *
 * <p>The heartbeat interval and inactivity timeout are loaded from
 * {@code config.properties}. If the configuration cannot be loaded, default timeout
 * values are used.</p>
 *
 * <p>The manager uses a single-threaded {@link ScheduledExecutorService}. The
 * {@link #start()} and {@link #stop()} methods are synchronized, while internal state
 * is guarded by atomic flags and a volatile timestamp.</p>
 */
public class HeartbeatManager {

    private final IView view;
    private final PingAction pingAction;
    private final ConnectionProtocol protocol;
    private final Long timeoutMillis;
    private final Long playerInactiveMillis;

    private volatile long lastReceivedPong;

    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> heartbeatTask;

    private final AtomicBoolean connectionLost = new AtomicBoolean(false);
    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * Creates a new heartbeat manager.
     *
     * <p>The constructor initializes the heartbeat state and loads heartbeat
     * configuration values from {@code config.properties}. If the configuration file
     * cannot be read, default values are used.</p>
     *
     * @param pingAction the action used to send ping messages to the server
     * @param view the view notified when a connection loss is detected
     */
    public HeartbeatManager(PingAction pingAction, IView view) {
        this(pingAction, view, null);
    }

    /**
     * Creates a new heartbeat manager bound to a specific connection protocol.
     *
     * <p>The constructor initializes the heartbeat state and loads heartbeat
     * configuration values from {@code config.properties}. If the configuration file
     * cannot be read, default values are used.</p>
     *
     * @param pingAction the action used to send ping messages to the server
     * @param view the view notified when a connection loss is detected
     * @param protocol the active connection protocol, or {@code null} if unspecified
     */
    public HeartbeatManager(PingAction pingAction, IView view, ConnectionProtocol protocol) {
        this.pingAction = pingAction;
        this.view = view;
        this.protocol = protocol;
        this.lastReceivedPong = System.currentTimeMillis();

        long pingTimeout = 5000L;
        long inactiveTimeout = 5000L;
        try {
            ConfigLoader config = new ConfigLoader("config.properties");
            pingTimeout = config.getLong("network.client.ping.timeout");
            inactiveTimeout = config.getLong("network.client.inactive");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Failed to load config properties, using default heartbeat timeouts");
        }
        this.timeoutMillis = pingTimeout;
        this.playerInactiveMillis = inactiveTimeout;
    }

    /**
     * Starts the heartbeat manager.
     *
     * <p>If the manager is already running, this method has no effect. Otherwise, it
     * creates a scheduler if needed and starts a periodic task that sends a ping and
     * checks whether the server has become inactive.</p>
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
     * Stops the heartbeat manager.
     *
     * <p>The scheduled heartbeat task is canceled, if present, and the scheduler is
     * shut down immediately. Calling this method multiple times is safe.</p>
     */
    public synchronized void stop() {
        stopInternal(true);
    }

    private synchronized void stopInternal(boolean mayInterrupt) {
        if (!running.getAndSet(false)) {
            return;
        }

        if (heartbeatTask != null) {
            heartbeatTask.cancel(mayInterrupt);
            heartbeatTask = null;
        }

        if (scheduler != null) {
            if (mayInterrupt) {
                scheduler.shutdownNow();
            } else {
                scheduler.shutdown();
            }
            scheduler = null;
        }
    }

    /**
     * Marks the server as alive.
     *
     * <p>This method refreshes the timestamp used to detect server inactivity. It can
     * be called whenever any message is received from the server.</p>
     */
    public void notifyServerAlive() {
        lastReceivedPong = System.currentTimeMillis();
    }

    /**
     * Marks that a pong response has been received from the server.
     *
     * <p>This method refreshes the timestamp used to detect server inactivity.</p>
     */
    public void notifyPong() {
        lastReceivedPong = System.currentTimeMillis();
    }

    /**
     * Handles a detected connection loss.
     *
     * <p>The connection-lost notification is executed only once. The method logs the
     * connection loss, stops the heartbeat scheduler without interrupting the current
     * thread, and notifies the view callback matching the active connection protocol.</p>
     */
    private void onConnectionLost() {
        if (!connectionLost.compareAndSet(false, true)) {
            return;
        }

        System.err.println("Connection lost with the server!");
        stopInternal(false);

        if (protocol == ConnectionProtocol.RMI) {
            view.onRmiConnectionError();
        } else {
            view.onSocketConnectionError();
        }
    }
}