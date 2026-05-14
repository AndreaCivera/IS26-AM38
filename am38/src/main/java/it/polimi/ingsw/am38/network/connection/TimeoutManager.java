package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.game.gamevent.event.PlayerDisconnected;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimeoutManager{

    private final SessionManager sessionManager;
    private final long clientTimeout;
    private final LobbyGame lobby;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public TimeoutManager(SessionManager sessionManager, long timeout, LobbyGame lobbyGame) {
        this.sessionManager = sessionManager;
        this.clientTimeout = timeout;
        this.lobby = lobbyGame;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();


            if (sessionManager.getAllSessions().isEmpty()) {
                stop();
                lobby.endGame();
                return;
            }

            for (PlayerSession session : sessionManager.getAllSessions()) {
                if (now - session.getLastClientMessageTime() > clientTimeout) {
                    handleDisconnect(session);
                }
            }
        }, 5, 5, TimeUnit.SECONDS);

    }

    private void handleDisconnect(PlayerSession session) {
        sessionManager.removePlayer(session.getTotem());
        lobby.onPlayerDisconnected(session.getTotem());
    }

    private void stop() {
        scheduler.shutdown();
    }
}
