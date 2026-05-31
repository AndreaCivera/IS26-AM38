package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.network.game.LobbyGame;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimeoutManager {

    private final SessionManager sessionManager;
    private final long clientTimeout;
    private final LobbyGame lobby;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private volatile boolean running = false;

    public TimeoutManager(SessionManager sessionManager, long timeout, LobbyGame lobbyGame) {
        this.sessionManager = sessionManager;
        this.clientTimeout = timeout;
        this.lobby = lobbyGame;
    }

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

    private void handleDisconnect(PlayerSession session) {
        if (session == null || session.isDisconnected()) {
            return;
        }

        lobby.onPlayerDisconnected(session.getTotem());
    }

    public void stop() {
        running = false;
        scheduler.shutdownNow();
    }
}
