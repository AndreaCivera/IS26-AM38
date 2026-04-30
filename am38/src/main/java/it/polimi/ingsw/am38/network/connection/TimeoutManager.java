package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.message.PlayerState;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TimeoutManager {

    private final SessionManager sessionManager;
    private final long clientTimeout;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public TimeoutManager(SessionManager sessionManager, long timeout) {
        this.sessionManager = sessionManager;
        this.clientTimeout = timeout;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();

            for (PlayerSession session : sessionManager.getAllSessions()) {
                if (now - session.getLastClientMessageTime() > clientTimeout) {
                    handleDisconnect(session);
                }
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    private void handleDisconnect(PlayerSession session) {
        Totem totem = session.getTotem();
        totem.setPlayerState(PlayerState.DISCONNECTED);

        sessionManager.removePlayer(totem);

        if (session.getConnection() != null) {
            session.getConnection().close();
        }
    }
}
