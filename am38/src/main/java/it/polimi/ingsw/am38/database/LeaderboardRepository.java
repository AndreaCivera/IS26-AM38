package it.polimi.ingsw.am38.database;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class LeaderboardRepository {

    private static final String SQL_INSERT =
            "INSERT INTO game_results (nickname, score, num_players, played_at) " +
                    "VALUES (?, ?, ?, ?)";

    private static final String SQL_BETTER_COUNT =
            "SELECT COUNT(*) FROM game_results " +
                    "WHERE num_players = ? AND score > ?";

    private static final String SQL_TOTAL =
            "SELECT COUNT(*) FROM game_results WHERE num_players = ?";


    private static final String SQL_LEADERBOARD =
            "SELECT " +
                    "  RANK() OVER (ORDER BY score DESC) AS position, " +
                    "  nickname, score, num_players, played_at " +
                    "FROM game_results " +
                    "WHERE num_players = ? " +
                    "ORDER BY score DESC, played_at ASC " +
                    "LIMIT ? OFFSET ?";


    public SaveResult saveResult(String nickname, int score, int numPlayers)
            throws SQLException {

        validateInputs(nickname, score, numPlayers);
        Connection conn = DatabaseConnection.getInstance().getConnection();

        conn.setAutoCommit(false);
        try {
            // 1. Inserimento
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
                ps.setString(1, nickname.trim());
                ps.setInt(2, score);
                ps.setInt(3, numPlayers);
                ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                ps.executeUpdate();
            }

            // 2. Posizione: quanti hanno score > mio score + 1
            int betterCount = countSingle(conn, SQL_BETTER_COUNT, numPlayers, score);
            int position    = betterCount + 1;

            // 3. Totale partite per numPlayers
            int total = countSingle(conn, SQL_TOTAL, numPlayers);

            conn.commit();
            return new SaveResult(position, total);

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public List<GameResultEntry> getLeaderboard(int numPlayers, int limit, int offset)
            throws SQLException {

        if (numPlayers < 1)  throw new IllegalArgumentException("numPlayers deve essere >= 1");
        if (limit < 1)       limit = 50;
        if (limit > 200)     limit = 200;
        if (offset < 0)      offset = 0;

        Connection conn = DatabaseConnection.getInstance().getConnection();
        List<GameResultEntry> results = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(SQL_LEADERBOARD)) {
            ps.setInt(1, numPlayers);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(new GameResultEntry(
                            rs.getInt("position"),
                            rs.getString("nickname"),
                            rs.getInt("score"),
                            rs.getInt("num_players"),
                            rs.getTimestamp("played_at").toLocalDateTime()
                    ));
                }
            }
        }
        return results;
    }


    public List<GameResultEntry> getLeaderboard(int numPlayers) throws SQLException {
        return getLeaderboard(numPlayers, 50, 0);
    }


    public int getPosition(int numPlayers, int score) throws SQLException {
        Connection conn = DatabaseConnection.getInstance().getConnection();
        return countSingle(conn, SQL_BETTER_COUNT, numPlayers, score) + 1;
    }

    private int countSingle(Connection conn, String sql, int... params)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void validateInputs(String nickname, int score, int numPlayers) {
        if (nickname == null || nickname.isBlank())
            throw new IllegalArgumentException("nickname non può essere vuoto");
        if (score < 0)
            throw new IllegalArgumentException("score deve essere >= 0");
        if (numPlayers < 1)
            throw new IllegalArgumentException("numPlayers deve essere >= 1");
    }
}
