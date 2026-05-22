package it.polimi.ingsw.am38.utils;

import it.polimi.ingsw.am38.database.ConnectionDBHandler;
import it.polimi.ingsw.am38.database.GameResultDAO;
import it.polimi.ingsw.am38.database.GameResultEntry;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    private static ConnectionDBHandler handler;
    private GameResultDAO dao;

    @BeforeAll
    static void init() {
        handler = new ConnectionDBHandler();
    }

    @BeforeEach
    void setup() throws Exception {
        dao = new GameResultDAO(handler.getConnection());
        cleanupTestRows();
    }

    @AfterEach
    void cleanup() throws Exception {
        cleanupTestRows();
    }

    private void cleanupTestRows() throws Exception {
        try (Connection conn = handler.getConnection()) {
            conn.createStatement().executeUpdate(
                    "DELETE FROM game_results WHERE nickname LIKE 'Test_%'"
            );
        }
    }

    private String uniqueName(String base) {
        return "Test_" + base + "_" + System.nanoTime();
    }

    // =========================
    // TEST CONNECTION
    // =========================
    @Test
    void testConnection_shouldBeOpenAndValid() throws Exception {
        try (Connection conn = handler.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
            assertTrue(conn.isValid(2));
        }
    }

    // =========================
    // TEST INSERT
    // =========================
    @Test
    void testInsert() throws Exception {
        int TEST_PLAYERS = 2;
        String nickname = uniqueName("Insert");

        GameResultEntry entry = new GameResultEntry(nickname, 100, TEST_PLAYERS);
        dao.save(entry);

        List<GameResultEntry> results = dao.getLeaderboard(TEST_PLAYERS);

        assertTrue(results.stream().anyMatch(e ->
                e.getNickname().equals(nickname) &&
                        e.getScore() == 100 &&
                        e.getNumPlayers() == TEST_PLAYERS
        ));
    }

    // =========================
    // TEST SELECT BY NUM PLAYERS
    // =========================
    @Test
    void testSelectByNumPlayers() throws Exception {
        int PLAYERS_1 = 3;
        int PLAYERS_2 = 4;

        dao.save(new GameResultEntry(uniqueName("P3"), 10, PLAYERS_1));
        dao.save(new GameResultEntry(uniqueName("P4"), 10, PLAYERS_2));

        List<GameResultEntry> results = dao.getLeaderboard(PLAYERS_1);

        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(e -> e.getNumPlayers() == PLAYERS_1));
    }

    // =========================
    // TEST ORDERING
    // =========================
    @Test
    void testOrdering() throws Exception {
        int TEST_PLAYERS = 5;

        dao.save(new GameResultEntry(uniqueName("Low"), 10, TEST_PLAYERS));
        dao.save(new GameResultEntry(uniqueName("Mid"), 50, TEST_PLAYERS));
        dao.save(new GameResultEntry(uniqueName("High"), 100, TEST_PLAYERS));

        List<GameResultEntry> results = dao.getLeaderboard(TEST_PLAYERS);

        assertTrue(results.size() >= 3);
        assertTrue(results.get(0).getScore() >= results.get(1).getScore());
        assertTrue(results.get(1).getScore() >= results.get(2).getScore());
    }

    // =========================
    // TEST RANK HIGHER SCORE
    // =========================
    @Test
    void testRankHigherScore() throws Exception {
        int TEST_PLAYERS = 2;

        GameResultEntry low = new GameResultEntry(uniqueName("Low"), 10, TEST_PLAYERS);
        GameResultEntry mid = new GameResultEntry(uniqueName("Mid"), 50, TEST_PLAYERS);
        GameResultEntry high = new GameResultEntry(uniqueName("High"), 100, TEST_PLAYERS);

        dao.save(low);
        dao.save(mid);
        dao.save(high);

        int rankLow = dao.getRank(low);
        int rankMid = dao.getRank(mid);
        int rankHigh = dao.getRank(high);

        assertTrue(rankHigh < rankMid);
        assertTrue(rankMid < rankLow);
    }

    // =========================
    // TEST RANK TIE BREAKER
    // =========================
    @Test
    void testRankTieBreaker() throws Exception {
        int TEST_PLAYERS = 3;

        GameResultEntry first = new GameResultEntry(uniqueName("First"), 100, TEST_PLAYERS);
        dao.save(first);

        Thread.sleep(1100);

        GameResultEntry second = new GameResultEntry(uniqueName("Second"), 100, TEST_PLAYERS);
        dao.save(second);

        int rankFirst = dao.getRank(first);
        int rankSecond = dao.getRank(second);

        assertTrue(rankFirst < rankSecond);
    }
}