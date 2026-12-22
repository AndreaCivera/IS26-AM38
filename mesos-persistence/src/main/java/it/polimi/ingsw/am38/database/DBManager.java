package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.DTO.GameResultEntry;

import java.sql.Connection;
import java.util.List;

/**
 * Manages the singleton instance of {@link ConnectionDBHandler} and provides
 * lifecycle-safe leaderboard query helpers.
 * <p>
 * Configuration is lazily loaded from external {@code .env} / {@code DB_*}
 * environment variables via {@link DatabaseConfigFactory#fromEnvironmentOrDefaultFile()}.
 * </p>
 */
public class DBManager {

    /**
     * Singleton instance of the database connection handler.
     */
    private static ConnectionDBHandler instance;

    /**
     * Returns the singleton instance of {@link ConnectionDBHandler}.
     *
     * @return the singleton instance of {@link ConnectionDBHandler}
     * @throws Exception if an error occurs while loading the configuration
     *                   or creating the connection handler
     */
    public static synchronized ConnectionDBHandler getInstance() throws Exception {
        if (instance == null) {
            DatabaseConfig config = DatabaseConfigFactory.fromEnvironmentOrDefaultFile();
            instance = new ConnectionDBHandler(config);
        }
        return instance;
    }

    /**
     * Retrieves the leaderboard for matches with {@code numOfPlayers} players,
     * ensuring the underlying JDBC connection is always closed.
     *
     * @param numOfPlayers the player count used to filter leaderboard entries
     * @return the ordered list of leaderboard entries
     * @throws Exception if configuration is missing or the query fails
     */
    public static List<GameResultEntry> getLeaderboard(int numOfPlayers) throws Exception {
        return getLeaderboard(getInstance(), numOfPlayers);
    }

    /**
     * Retrieves the leaderboard using the provided connection handler and closes
     * the JDBC connection via try-with-resources.
     *
     * @param handler the connection handler used to open the JDBC connection
     * @param numOfPlayers the player count used to filter leaderboard entries
     * @return the ordered list of leaderboard entries
     * @throws Exception if opening the connection or executing the query fails
     */
    static List<GameResultEntry> getLeaderboard(ConnectionDBHandler handler, int numOfPlayers) throws Exception {
        try (Connection connection = handler.getConnection()) {
            GameResultDAO dao = new GameResultDAO(connection);
            return dao.getLeaderboard(numOfPlayers);
        }
    }
}
