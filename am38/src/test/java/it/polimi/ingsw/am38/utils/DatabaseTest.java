package it.polimi.ingsw.am38.utils;

import it.polimi.ingsw.am38.database.ConnectionDBHandler;
import it.polimi.ingsw.am38.database.GameResultDAO;
import it.polimi.ingsw.am38.database.GameResultEntry;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.SQLException;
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
    void setup() throws SQLException {
        dao = new GameResultDAO(handler.getConnection());
    }

    @AfterEach
    void cleanup() throws Exception {
        try (Connection conn = handler.getConnection()) {
            conn.createStatement().executeUpdate(
                    "DELETE FROM game_results WHERE nickname LIKE 'Test_%'"
            );
        }
    }

    @Test
    void testInsert() throws Exception {
        GameResultEntry entry = new GameResultEntry("Test_Insert", 100, 2);

        dao.save(entry);

        List<GameResultEntry> results = dao.getLeaderboard(2);

        assertTrue(results.stream().anyMatch(e ->
                e.getNickname().equals("Test_Insert") &&
                        e.getScore() == 100
        ));
    }

    @Test
    void testSelectByNumPlayers() throws Exception {
        dao.save(new GameResultEntry("Test_P2", 10, 2));
        dao.save(new GameResultEntry("Test_P3", 10, 3));

        List<GameResultEntry> results = dao.getLeaderboard(2);

        assertTrue(results.stream().allMatch(e -> e.getNumPlayers() == 2));
    }

    @Test
    void testOrdering() throws Exception {
        dao.save(new GameResultEntry("Test_Low", 10, 4));
        dao.save(new GameResultEntry("Test_Mid", 50, 4));
        dao.save(new GameResultEntry("Test_High", 100, 4));

        List<GameResultEntry> results = dao.getLeaderboard(4);

        assertTrue(results.get(0).getScore() >= results.get(1).getScore());
        assertTrue(results.get(1).getScore() >= results.get(2).getScore());
    }

    @Test
    void testRankHigherScore() throws Exception {
        int TEST_PLAYERS = 99;

        dao.save(new GameResultEntry("Test_Low", 10, TEST_PLAYERS));
        dao.save(new GameResultEntry("Test_Mid", 50, TEST_PLAYERS));

        GameResultEntry high =
                new GameResultEntry("Test_High", 100, TEST_PLAYERS);

        dao.save(high);

        int rank = dao.getRank(high);

        assertEquals(1, rank);
    }

    @Test
    void testRankTieBreaker() throws Exception {
        GameResultEntry first = new GameResultEntry("Test_First", 100, 2);
        dao.save(first);

        Thread.sleep(1000);

        GameResultEntry second = new GameResultEntry("Test_Second", 100, 2);
        dao.save(second);

        int rankFirst = dao.getRank(first);
        int rankSecond = dao.getRank(second);

        assertTrue(rankFirst < rankSecond);
    }
}