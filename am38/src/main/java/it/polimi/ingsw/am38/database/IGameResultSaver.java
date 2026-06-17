package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

import java.util.Map;

/**
 * Defines a contract for saving the results of a game.
 * Implementations of this interface are responsible for
 * persisting the provided {@link ScoringResults} in a
 * specific storage system (e.g., database, file, etc.).
 */
public interface IGameResultSaver {

    /**
     * Saves the given scoring results.
     *
     * @param scoringResults the scoring results to be saved
     */
    void save(Map<Totem,Integer> scoringResults);
}