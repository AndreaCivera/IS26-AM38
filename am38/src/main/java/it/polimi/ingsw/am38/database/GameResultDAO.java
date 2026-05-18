package it.polimi.ingsw.am38.database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GameResultDAO {

    private final Connection connection;

    public GameResultDAO(Connection connection) {
        this.connection = connection;
    }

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

    public int getRank(GameResultEntry entry) throws SQLException {
        String query = """
            SELECT COUNT(*) + 1 AS player_rank
            FROM game_results
            WHERE num_players = ?
            AND (score > ? OR (score = ? AND played_at < ?))
        """;

        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, entry.getNumPlayers());
            stmt.setInt(2, entry.getScore());
            stmt.setInt(3, entry.getScore());
            stmt.setTimestamp(4, Timestamp.valueOf(entry.getPlayedAt()));

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("player_rank");
                } else {
                    throw new SQLException("Impossibile calcolare il rank");
                }
            }
        }
    }
}