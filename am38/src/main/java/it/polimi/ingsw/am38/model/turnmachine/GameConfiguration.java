package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.math.BigInteger;
import java.util.List;

/**
 * Represents the configuration used to create and initialize a game.
 * <p>
 * This class stores the number of players, the game identifier, the game name
 * and the list of player totems associated with the game.
 * </p>
 */
public class GameConfiguration {
    /**
     * Number of players in the game.
     */
    private final Integer numOfPlayer;

    /**
     * Unique identifier of the game.
     */
    private final BigInteger gameId;

    /**
     * Name of the game.
     */
    private final String gameName;

    /**
     * List of totems associated with the players in the game.
     */
    private final List<Totem> totems;

    /**
     * Creates a new game configuration.
     *
     * @param numOfPlayer the number of players in the game
     * @param gameId the unique game identifier
     * @param gameName the name of the game
     * @param totems the list of player totems
     */
    public GameConfiguration(Integer numOfPlayer, BigInteger gameId, String gameName, List<Totem> totems) {
        this.numOfPlayer = numOfPlayer;
        this.gameId = gameId;
        this.gameName = gameName;
        this.totems = totems;
    }

    /**
     * Returns the number of players in the game.
     *
     * @return the number of players
     */
    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }

    /**
     * Returns the unique game identifier.
     *
     * @return the game identifier
     */
    public BigInteger getGameId() {
        return gameId;
    }

    /**
     * Returns the game name.
     *
     * @return the game name
     */
    public String getGameName() {
        return gameName;
    }

    /**
     * Returns the player totems associated with the game.
     *
     * @return the list of player totems
     */
    public List<Totem> getTotems() {
        return totems;
    }
}