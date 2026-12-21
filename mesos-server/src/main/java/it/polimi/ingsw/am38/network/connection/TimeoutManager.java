package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.network.server.LobbyGame;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Periodically checks player sessions to detect client timeouts.
 *
 * <p>This class schedules a repeated task that inspects the {@link PlayerSession}
 * instances managed by a {@link SessionManager}. If an active session has not sent
 * a client message within the configured timeout interval, the corresponding player
 * is reported as disconnected to the {@link LobbyGame}.</p>
 *
 * <p>The timeout check is executed by a single-threaded {@link ScheduledExecutorService}.
 * Calling {@link #start()} schedules the periodic task, while calling {@link #stop()}
 * shuts down the scheduler.</p>
 */
public class TimeoutManager {

    private final SessionManager sessionManager;
    private final long clientTimeout;
    private final LobbyGame lobby;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    private volatile boolean running = false;

    /**
     * Creates a new timeout manager.
     *
     * @param sessionManager the session manager that provides the sessions to check
     * @param timeout the maximum allowed time, in milliseconds, since the last client
     *                message before a session is considered timed out
     * @param lobbyGame the lobby to notify when a player timeout is detected
     */
    public TimeoutManager(SessionManager sessionManager, long timeout, LobbyGame lobbyGame) {
        this.sessionManager = sessionManager;
        this.clientTimeout = timeout;
        this.lobby = lobbyGame;
    }

    /**
     * Starts the periodic timeout checking task.
     *
     * <p>If the manager is already running, this method has no effect. Once
     * {@link #stop()} has been called, this instance should not be started again
     * because its scheduler is shut down.</p>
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
     * Checks all managed sessions and handles the ones that exceeded the configured
     * client timeout.
     *
     * <p>Disconnected sessions, sessions waiting for reconnection and sessions with
     * invalid timestamps are ignored.</p>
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
     * Handles a timed-out session by notifying the lobby.
     *
     * <p>If the session is {@code null} or already disconnected, no action is performed.</p>
     *
     * @param session the session that exceeded the client timeout
     */
    private void handleDisconnect(PlayerSession session) {
        if (session == null || session.isDisconnected()) {
            return;
        }

        lobby.onPlayerDisconnected(session.getTotem());
    }

    /**
     * Stops the periodic timeout checking task.
     *
     * <p>This method marks the manager as not running and attempts to shut down the
     * scheduler immediately. After this method has been called, this timeout manager
     * instance is not intended to be restarted.</p>
     */
    public void stop() {
        running = false;
        scheduler.shutdownNow();
    }
}