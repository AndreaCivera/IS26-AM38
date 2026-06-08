package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

/**
 * Defines a component responsible for saving game results.
 * <p>
 * Implementations of this interface handle the persistence of
 * {@link ScoringResults}, for example by storing them in a database
 * or in another storage system.
 * </p>
 */
public interface IGameResultSaver {

    /**
     * Saves the specified game results.
     *
     * @param scoringResults the game results to save
     */
    void save(ScoringResults scoringResults);
}