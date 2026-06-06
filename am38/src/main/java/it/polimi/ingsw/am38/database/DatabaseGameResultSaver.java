package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

import java.sql.Connection;
import java.util.Map;

public class DatabaseGameResultSaver implements IGameResultSaver {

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