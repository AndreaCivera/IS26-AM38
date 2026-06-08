package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.network.LobbyGame;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Periodically checks player sessions for client timeouts and notifies the lobby
 * when a timeout occurs.
 *
 * <p>This manager schedules a repeating task that inspects all {@link PlayerSession}
 * instances managed by {@link SessionManager}. If a session has not reported a client
 * heartbeat within the configured timeout window, the manager triggers the lobby's
 * disconnect handler for that player.</p>
 *
 * <p>The class uses a single-threaded {@link ScheduledExecutorService} to perform
 * periodic checks. Calling {@link #start()} will schedule the periodic task; calling
 * {@link #stop()} will attempt to stop it immediately.</p>
 */
public class TimeoutManager {

    private final SessionManager sessionManager;
    private final long clientTimeout;
    private final LobbyGame lobby;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private volatile boolean running = false;

    /**
     * Constructs a TimeoutManager.
     *
     * @param sessionManager the {@link SessionManager} that provides the sessions to check
     * @param timeout the timeout threshold in milliseconds; if a session's last client
     *                message is older than this value, the session is considered timed out
     * @param lobbyGame the {@link LobbyGame} instance to notify when a timeout occurs
     */
    public TimeoutManager(SessionManager sessionManager, long timeout, LobbyGame lobbyGame) {
        this.sessionManager = sessionManager;
        this.clientTimeout = timeout;
        this.lobby = lobbyGame;
    }

    /**
     * Starts the periodic timeout checking task.
     *
     * <p>If the manager is already running, calling this method has no effect.</p>
     */
    public void start() {
        if (running) {
            return;
        }

        running = true;

        scheduler.scheduleAtFixedRate(() -> {
            try {
                checkTimeouts();
            } catch (Exception e) {
                System.err.println("[TIMEOUT ERROR] " + e.getMessage());
                e.printStackTrace();
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    /**
     * Performs a single pass over all sessions and handles those that exceeded the
     * configured client timeout.
     *
     * <p>The method ignores sessions that are disconnected or have reconnection pending,
     * and it skips sessions with invalid timestamps.</p>
     */
    private void checkTimeouts() {
        long now = System.currentTimeMillis();

        for (PlayerSession session : sessionManager.getAllSessions()) {
            if (session == null) {
                continue;
            }

            if (session.isDisconnected()) {
                continue;
            }

            if (session.isReconnectionPending()) {
                continue;
            }

            long lastClientMessageTime = session.getLastClientMessageTime();

            if (lastClientMessageTime <= 0) {
                continue;
            }

            long elapsed = now - lastClientMessageTime;

            if (elapsed > clientTimeout) {
                System.out.println("[TIMEOUT] Player timed out: "
                        + session.getTotem().getPlayerName()
                        + " elapsed=" + elapsed
                        + " timeout=" + clientTimeout);
                handleDisconnect(session);
            }
        }
    }

    /**
     * Handles a timed-out session by delegating to the lobby's disconnect handler.
     *
     * <p>If the session is null or already disconnected, the method returns without action.</p>
     *
     * @param session the timed-out {@link PlayerSession}
     */
    private void handleDisconnect(PlayerSession session) {
        if (session == null || session.isDisconnected()) {
            return;
        }

        lobby.onPlayerDisconnected(session.getTotem());
    }

    /**
     * Stops the periodic checking task and attempts to shut down the scheduler immediately.
     *
     * <p>After calling this method the manager can be restarted by creating a new instance
     * or by reinitializing the scheduler (not supported by this class).</p>
     */
    public void stop() {
        running = false;
        scheduler.shutdownNow();
    }
}