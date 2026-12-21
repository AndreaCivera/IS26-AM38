package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.DTO.GameResultEntry;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) for managing {@link GameResultEntry} records
 * in the database.
 * <p>
 * This class provides methods to save game results, retrieve the leaderboard
 * for a specific number of players, and compute the rank of a given result.
 * </p>
 */
public class GameResultDAO {

    /**
     * The database connection used to execute queries.
     */
    private final Connection connection;

    /**
     * Creates a new DAO instance using the given database connection.
     *
     * @param connection the database connection to use
     */
    public GameResultDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Saves a game result entry into the database.
     * <p>
     * The entry is inserted into the {@code game_results} table with the
     * player's nickname, score, number of players, and timestamp.
     * </p>
     *
     * @param entry the game result entry to save
     * @throws SQLException if an error occurs while executing the insert statement
     */
    public void save(GameResultEntry entry) throws SQLException {
        String query = """
            INSERT INTO game_results (nickname, score, num_players, played_at)
            VALUES (?, ?, ?, ?)
        """;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, entry.getNickname());
            stmt.setInt(2, entry.getScore());
            stmt.setInt(3, entry.getNumPlayers());
            stmt.setTimestamp(4, Timestamp.valueOf(entry.getPlayedAt()));

            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves the leaderboard for games played with the specified number of players.
     * <p>
     * Results are ordered by score in descending order and, in case of ties,
     * by play time in ascending order.
     * </p>
     *
     * @param numPlayers the number of players used to filter the leaderboard
     * @return a list of {@link GameResultEntry} objects representing the leaderboard
     * @throws SQLException if an error occurs while executing the query
     */
    public List<GameResultEntry> getLeaderboard(int numPlayers) throws SQLException {
        String query = """
            SELECT nickname, score, num_players, played_at
            FROM game_results
            WHERE num_players = ?
            ORDER BY score DESC, played_at ASC
        """;

        List<GameResultEntry> leaderboard = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, numPlayers);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    String nickname = rs.getString("nickname");
                    int score = rs.getInt("score");
                    int players = rs.getInt("num_players");

                    Timestamp ts = rs.getTimestamp("played_at");
                    LocalDateTime playedAt = (ts != null)
                            ? ts.toLocalDateTime()
                            : LocalDateTime.now();

                    GameResultEntry entry = new GameResultEntry(
                            nickname,
                            score,
                            players,
                            playedAt
                    );

                    leaderboard.add(entry);
                }
            }
        }

        return leaderboard;
    }

}