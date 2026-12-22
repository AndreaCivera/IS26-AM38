package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.model.API.IGameResultSaver;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;

/**
 * Implementation of {@link IGameResultSaver} that persists final game results
 * atomically to a relational database.
 * <p>
 * All player records for a completed match are written inside a single explicit
 * JDBC transaction so that a partial failure rolls back every insert from that
 * match. When optional database configuration is absent, persistence is skipped
 * gracefully without printing stack traces.
 * </p>
 */
public class DatabaseGameResultSaver implements IGameResultSaver {

    /**
     * Functional supplier for obtaining a JDBC connection.
     */
    @FunctionalInterface
    interface ConnectionSupplier {
        Connection get() throws Exception;
    }

    private final ConnectionSupplier connectionSupplier;

    /**
     * Creates a new result saver backed by {@link DBManager}.
     * Required public no-arg constructor for Java {@link java.util.ServiceLoader}.
     */
    public DatabaseGameResultSaver() {
        this(() -> DBManager.getInstance().getConnection());
    }

    /**
     * Creates a new result saver using a custom connection supplier (primarily for testing).
     *
     * @param connectionSupplier supplier producing a JDBC connection per save call
     */
    DatabaseGameResultSaver(ConnectionSupplier connectionSupplier) {
        this.connectionSupplier = connectionSupplier;
    }

    /**
     * Saves the final game results into the database inside a single transaction.
     *
     * @param scoringResults the map containing each player and their final score
     */
    @Override
    public void save(Map<Totem, Integer> scoringResults) {
        if (scoringResults == null || scoringResults.isEmpty()) {
            return;
        }

        try (Connection conn = connectionSupplier.get()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                GameResultDAO dao = new GameResultDAO(conn);
                int numPlayers = scoringResults.size();

                for (Map.Entry<Totem, Integer> entry : scoringResults.entrySet()) {
                    GameResultEntry gameResultEntry = new GameResultEntry(
                            entry.getKey().getPlayerName(),
                            entry.getValue(),
                            numPlayers
                    );
                    dao.save(gameResultEntry);
                }

                conn.commit();
            } catch (Exception e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    conn.setAutoCommit(previousAutoCommit);
                } catch (SQLException ignored) {
                }
            }

        } catch (DatabaseNotConfiguredException e) {
            System.out.println("[DB] Leaderboard database not configured; skipping result persistence.");
        } catch (Exception e) {
            System.err.println("[DB] Error saving results to database (transaction rolled back): " + e.getMessage());
            e.printStackTrace();
        }
    }
}
