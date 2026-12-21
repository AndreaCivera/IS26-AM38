package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.model.API.IGameResultSaver;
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
 * for each player included in the provided final results.
 * </p>
 *
 * <p>
 * For each entry contained in the results map, a {@link GameResultEntry}
 * object is created containing:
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
     * This method stores one database entry for each player contained in the
     * provided results map.
     * </p>
     *
     * @param scoringResults the map containing each player and their final score
     */
    @Override
    public void save(Map<Totem, Integer> scoringResults) {
        try (Connection conn = DBManager.getInstance().getConnection()) {
            GameResultDAO dao = new GameResultDAO(conn);

            for (Map.Entry<Totem, Integer> entry : scoringResults.entrySet()) {
                GameResultEntry gameResultEntry = new GameResultEntry(
                        entry.getKey().getPlayerName(),
                        entry.getValue(),
                        scoringResults.size()
                );

                dao.save(gameResultEntry);
            }

        } catch (Exception e) {
            System.out.println("Error in saving results to database");
            e.printStackTrace();
        }
    }
}