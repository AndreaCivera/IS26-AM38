package it.polimi.ingsw.am38.utils;

import it.polimi.ingsw.am38.database.ConnectionDBHandler;
import it.polimi.ingsw.am38.database.DatabaseConfig;
import it.polimi.ingsw.am38.database.GameResultDAO;
import it.polimi.ingsw.am38.database.GameResultEntry;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseTest {

    private static final String TABLE_GAME_RESULTS = "game_results";
    private static final String TEST_NICKNAME_PREFIX = "Test_%";

    private static ConnectionDBHandler handler;
    private GameResultDAO dao;

    @BeforeAll
    static void init() {
        DatabaseConfig config = new DatabaseConfig(
                DatabaseConfig.DbType.MYSQL,
                "localhost",
                3306,
                "am38",
                "root",
                ""
        );

        handler = new ConnectionDBHandler(config);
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
        String sql = "DELETE FROM " + TABLE_GAME_RESULTS + " WHERE nickname LIKE ?";

        try (Connection conn = handler.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, TEST_NICKNAME_PREFIX);
            statement.executeUpdate();
        }
    }

    private String uniqueName(String base) {
        return "Test_" + base + "_" + System.nanoTime();
    }

    @Test
    void testConnection_shouldBeOpenAndValid() throws Exception {
        try (Connection conn = handler.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
            assertTrue(conn.isValid(2));
        }
    }

    @Test
    void testInsert() throws Exception {
        int testPlayers = 2;
        String nickname = uniqueName("Insert");

        GameResultEntry entry = new GameResultEntry(nickname, 100, testPlayers);
        dao.save(entry);

        List<GameResultEntry> results = dao.getLeaderboard(testPlayers);

        assertTrue(results.stream().anyMatch(e ->
                e.getNickname().equals(nickname)
                        && e.getScore() == 100
                        && e.getNumPlayers() == testPlayers
        ));
    }

    @Test
    void testSelectByNumPlayers() throws Exception {
        int players1 = 3;
        int players2 = 4;

        dao.save(new GameResultEntry(uniqueName("P3"), 10, players1));
        dao.save(new GameResultEntry(uniqueName("P4"), 10, players2));

        List<GameResultEntry> results = dao.getLeaderboard(players1);

        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(e -> e.getNumPlayers() == players1));
    }

    @Test
    void testOrdering() throws Exception {
        int testPlayers = 5;

        dao.save(new GameResultEntry(uniqueName("Low"), 10, testPlayers));
        dao.save(new GameResultEntry(uniqueName("Mid"), 50, testPlayers));
        dao.save(new GameResultEntry(uniqueName("High"), 100, testPlayers));

        List<GameResultEntry> results = dao.getLeaderboard(testPlayers);

        assertTrue(results.size() >= 3);
        assertTrue(results.get(0).getScore() >= results.get(1).getScore());
        assertTrue(results.get(1).getScore() >= results.get(2).getScore());
    }

    @Test
    void testRankHigherScore() throws Exception {
        int testPlayers = 2;

        GameResultEntry low = new GameResultEntry(uniqueName("Low"), 10, testPlayers);
        GameResultEntry mid = new GameResultEntry(uniqueName("Mid"), 50, testPlayers);
        GameResultEntry high = new GameResultEntry(uniqueName("High"), 100, testPlayers);

        dao.save(low);
        dao.save(mid);
        dao.save(high);

        int rankLow = dao.getRank(low);
        int rankMid = dao.getRank(mid);
        int rankHigh = dao.getRank(high);

        assertTrue(rankHigh < rankMid);
        assertTrue(rankMid < rankLow);
    }

    @Test
    void testRankTieBreaker() throws Exception {
        int testPlayers = 3;

        GameResultEntry first = new GameResultEntry(uniqueName("First"), 100, testPlayers);
        dao.save(first);

        Thread.sleep(1100);

        GameResultEntry second = new GameResultEntry(uniqueName("Second"), 100, testPlayers);
        dao.save(second);

        int rankFirst = dao.getRank(first);
        int rankSecond = dao.getRank(second);

        assertTrue(rankFirst < rankSecond);
    }
}