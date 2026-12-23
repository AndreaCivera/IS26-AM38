package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.update.TCPConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LobbyGameManagerTest {

    private LobbyGameManager manager;

    @AfterEach
    void tearDown() {
        if (manager != null) {
            manager.shutdown();
        }
    }

    @Test
    void duplicateLobbyNameIsRejectedWithoutReplacingActiveLobby() {
        manager = new LobbyGameManager(false);
        manager.addNewGameLobby(new GameParameters(2, "MesosGame1"));
        LobbyGame original = manager.getGameById("MesosGame1");

        ConnectionException ex = assertThrows(
                ConnectionException.class,
                () -> manager.addNewGameLobby(new GameParameters(4, "MesosGame1"))
        );

        assertEquals(ConnectionErrorType.LOBBY_ALREADY_EXISTS, ex.getErrorType());
        assertSame(original, manager.getGameById("MesosGame1"));

        List<GameParameters> games = manager.getAllGamesAsList();
        assertEquals(1, games.size());
        assertEquals(2, games.getFirst().numberOfPlayers());
    }

    @Test
    void invalidPlayerCountsAndBlankNamesAreRejectedWithoutModifyingMaps() {
        manager = new LobbyGameManager(false);

        ConnectionException tooFew = assertThrows(
                ConnectionException.class,
                () -> manager.addNewGameLobby(new GameParameters(1, "TooSmall"))
        );
        assertEquals(ConnectionErrorType.INVALID_LOBBY_PARAMETERS, tooFew.getErrorType());

        ConnectionException tooMany = assertThrows(
                ConnectionException.class,
                () -> manager.addNewGameLobby(new GameParameters(6, "TooLarge"))
        );
        assertEquals(ConnectionErrorType.INVALID_LOBBY_PARAMETERS, tooMany.getErrorType());

        ConnectionException blankName = assertThrows(
                ConnectionException.class,
                () -> manager.addNewGameLobby(new GameParameters(3, "   "))
        );
        assertEquals(ConnectionErrorType.INVALID_LOBBY_PARAMETERS, blankName.getErrorType());

        assertTrue(manager.getAllGamesAsList().isEmpty());

        manager.addNewGameLobby(new GameParameters(2, "MinPlayers"));
        manager.addNewGameLobby(new GameParameters(5, "MaxPlayers"));
        assertEquals(2, manager.getAllGamesAsList().size());
    }

    @Test
    void destroyLobbyStopsConsumerThreadWithoutInterruptingCaller() throws Exception {
        manager = new LobbyGameManager(false);
        manager.addNewGameLobby(new GameParameters(2, "CleanupLobby"));
        LobbyGame lobby = manager.getGameById("CleanupLobby");

        waitUntil(lobby::isConsumerRunning, 2000);
        assertTrue(lobby.isConsumerRunning(), "Lobby consumer thread should be running");

        lobby.onPlayerDisconnected(new Totem("SoloPlayer", ColorType.WHITE));

        assertFalse(Thread.currentThread().isInterrupted(),
                "Caller thread must not be interrupted when destroying a lobby");
        assertTrue(lobby.isDestroyed());
        assertTrue(manager.getAllGamesAsList().isEmpty());

        waitUntil(() -> !lobby.isConsumerRunning(), 2000);
        assertFalse(lobby.isConsumerRunning(), "Lobby consumer thread should terminate after destroyLobby");
    }

    @Test
    void tcpConnectionDoesNotLogReconnectionTokenIdToStdout() throws Exception {
        Totem totem = new Totem("Alice", ColorType.WHITE);
        StringWriter socketOut = new StringWriter();
        try (Socket socket = new Socket()) {
            TCPConnection tcpConnection = new TCPConnection(socket, new PrintWriter(socketOut, true));

            PrintStream originalOut = System.out;
            ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
            try {
                System.setOut(new PrintStream(capturedOut, true, StandardCharsets.UTF_8));
                tcpConnection.updateAcceptedConnection(totem);
            } finally {
                System.setOut(originalOut);
            }

            String wirePayload = socketOut.toString();
            String stdoutLog = capturedOut.toString(StandardCharsets.UTF_8);

            assertTrue(wirePayload.contains(totem.getId().toString()),
                    "Client socket wire message must still carry the assigned totem ID");
            assertFalse(stdoutLog.contains(totem.getId().toString()),
                    "Server stdout log must never expose the reconnection token ID");
            assertTrue(stdoutLog.contains("Alice"));
        }
    }

    private static void waitUntil(java.util.function.BooleanSupplier condition, long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (!condition.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
    }
}
