package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

import java.sql.Connection;
import java.util.Map;

/**
 * Implementation of {@link IGameResultSaver} that stores game results
 * in a database.
 * <p>
 * This class retrieves a database connection through {@link DBManager},
 * creates an instance of {@link GameResultDAO}, and saves one record
 * for each player included in the final results.
 * </p>
 *
 * <p>
 * For each entry contained in the best results of {@link ScoringResults},
 * a {@link GameResultEntry} object is created containing:
 * </p>
 * <ul>
 *     <li>the player's name</li>
 *     <li>the player's score</li>
 *     <li>the total number of players in the results</li>
 * </ul>
 *
 * <p>
 * Any exceptions thrown during the save operation are caught
 * and printed to the standard output/error stream.
 * </p>
 */
public class DatabaseGameResultSaver implements IGameResultSaver {

    /**
     * Saves the final game results into the database.
     * <p>
     * This method retrieves the best results from {@link ScoringResults}
     * and stores one database entry for each player contained in the map
     * returned by {@link ScoringResults#getBestResults()}.
     * </p>
     *
     * @param scoringResults the object containing the final results to save
     */
    @Override
    public void save(ScoringResults scoringResults) {
        try (Connection conn = DBManager.getInstance().getConnection()) {
            GameResultDAO dao = new GameResultDAO(conn);
            Map<Totem, Integer> scoring = scoringResults.getBestResults();

            for (Map.Entry<Totem, Integer> entry : scoring.entrySet()) {
                GameResultEntry gameResultEntry = new GameResultEntry(
                        entry.getKey().getPlayerName(),
                        entry.getValue(),
                        scoring.size()
                );

                dao.save(gameResultEntry);
            }

        } catch (Exception e) {
            System.out.println("Error in saving results to database");
            e.printStackTrace();
        }
    }
}
