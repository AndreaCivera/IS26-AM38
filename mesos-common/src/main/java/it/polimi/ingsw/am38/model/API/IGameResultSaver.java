package it.polimi.ingsw.am38.model.API;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.Map;

/**
 * Defines a contract for saving game results.
 * <p>
 * Implementations of this interface are responsible for persisting the provided
 * map of players and scores in a specific storage system, such as a database
 * or a file.
 * </p>
 */
public interface IGameResultSaver {

    /**
     * Saves the given scoring results.
     *
     * @param scoringResults the map containing each player and their final score
     */
    void save(Map<Totem,Integer> scoringResults);
}