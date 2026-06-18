package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.Map;

/**
 * Represents the virtual scoring table of a player on the client side.
 *
 * <p>This class stores the player's food points, prestige points, the number of
 * owned characters grouped by character type and the number of owned inventions
 * grouped by invention type.</p>
 */
public class VirtualScoringTable {

    /**
     * The current food points of the player.
     */
    private FoodPoint foodPoints;

    /**
     * The current prestige points of the player.
     */
    private PrestigePoint prestigePoints;

    /**
     * The number of characters owned for each character type.
     */
    private final Map<CharacterType, Integer> numOfCharacters;

    /**
     * The number of inventions owned for each invention type.
     */
    private final Map<Invention, Integer> numOfInventions;

    /**
     * Creates a new virtual scoring table.
     *
     * @param foodPoints the player's food points
     * @param prestigePoints the player's prestige points
     * @param numOfCharacters the number of characters owned for each character type
     * @param numOfInventions the number of inventions owned for each invention type
     */
    public VirtualScoringTable(FoodPoint foodPoints,
                               PrestigePoint prestigePoints,
                               Map<CharacterType, Integer> numOfCharacters,
                               Map<Invention, Integer> numOfInventions) {
        this.foodPoints = foodPoints;
        this.prestigePoints = prestigePoints;
        this.numOfCharacters = numOfCharacters;
        this.numOfInventions = numOfInventions;
    }

    /**
     * Returns the player's prestige points.
     *
     * @return the current prestige points
     */
    public PrestigePoint getPrestigePoints() {
        return prestigePoints;
    }

    /**
     * Returns the player's food points.
     *
     * @return the current food points
     */
    public FoodPoint getFoodPoints() {
        return foodPoints;
    }

    /**
     * Returns the total number of character cards owned by the player.
     *
     * @return the total number of owned characters
     */
    public int getTotalCharacters() {
        int total = 0;
        for (Integer count : numOfCharacters.values()) {
            total += count;
        }
        return total;
    }

    /**
     * Returns the number of characters owned for the specified character type.
     *
     * @param type the character type to check
     * @return the number of owned characters of the specified type
     */
    public Integer getNumOfCharacters(CharacterType type) {
        return numOfCharacters.get(type);
    }

    /**
     * Returns the character count map.
     *
     * @return the map containing character counts by type
     */
    public Map<CharacterType, Integer> getNumOfCharactersMap() {
        return numOfCharacters;
    }

    /**
     * Returns the invention count map.
     *
     * @return the map containing invention counts by type
     */
    public Map<Invention, Integer> getNumOfInventionsMap() {
        return numOfInventions;
    }

    /**
     * Sets the player's prestige points.
     *
     * @param prestigePoints the new prestige points
     */
    public void setPrestigePoints(PrestigePoint prestigePoints) {
        this.prestigePoints = prestigePoints;
    }

    /**
     * Sets the player's food points.
     *
     * @param foodPoints the new food points
     */
    public void setFoodPoints(FoodPoint foodPoints) {
        this.foodPoints = foodPoints;
    }

    /**
     * Increases by one the number of owned inventions for the specified invention type.
     *
     * @param invention the invention type to add
     */
    public void addInvention(Invention invention) {
        numOfInventions.put(
                invention,
                numOfInventions.getOrDefault(invention, 0) + 1
        );
    }

    /**
     * Increases by one the number of owned characters for the specified character type.
     *
     * @param type the character type to add
     */
    public void addCharacter(CharacterType type) {
        numOfCharacters.put(type, numOfCharacters.getOrDefault(type, 0) + 1);
    }
}