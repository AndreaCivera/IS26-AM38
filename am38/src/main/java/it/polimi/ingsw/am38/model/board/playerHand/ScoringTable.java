package it.polimi.ingsw.am38.model.board.playerHand;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores all scoring-related data associated with a player.
 * <p>
 * This class keeps track of:
 * </p>
 * <ul>
 *     <li>modifier values used during scoring</li>
 *     <li>food points</li>
 *     <li>prestige points</li>
 *     <li>the number of characters owned by type</li>
 *     <li>the number of inventions owned by type</li>
 * </ul>
 */
public class ScoringTable {

    /**
     * Table containing the active scoring modifiers.
     */
    private final ModifierTable modifiers;

    /**
     * The current amount of food points.
     */
    private final FoodPoint foodPoints;

    /**
     * The current amount of prestige points.
     */
    private final PrestigePoint prestigePoints;

    /**
     * Tracks the number of characters owned for each character type.
     */
    private final Map<CharacterType, Integer> numOfCharacters;

    /**
     * Tracks the number of inventions owned for each invention type.
     */
    private final Map<Invention, Integer> numOfInventions;

    /**
     * The current amount of food points that can be used as a building discount.
     */
    private FoodPoint buildingDiscountPoints;

    /**
     * Creates a new scoring table with all values initialized to their defaults.
     * <p>
     * Food points and prestige points start at 0, all modifiers are initialized
     * through a new {@link ModifierTable}, all invention counters are empty,
     * and all character counters are initialized to 0.
     * </p>
     */
    public ScoringTable() {
        this.modifiers = new ModifierTable();
        this.foodPoints = new FoodPoint(0);
        this.prestigePoints = new PrestigePoint(0);
        this.numOfInventions = new EnumMap<>(Invention.class);
        this.numOfCharacters = new HashMap<>();
        this.buildingDiscountPoints = new FoodPoint(0);

        for (CharacterType type : CharacterType.values()) {
            numOfCharacters.put(type, 0);
        }
    }

    /**
     * Associates the given value with the specified modifier key.
     *
     * @param key the modifier key
     * @param value the value to associate with the key
     * @param <T> the type of the modifier value
     */
    public <T> void put(ModifierKey<T> key, T value) {
        modifiers.put(key, value);
    }

    /**
     * Returns the value associated with the specified modifier key.
     *
     * @param key the modifier key
     * @param <T> the type of the modifier value
     * @return the value associated with the key
     */
    public <T> T get(ModifierKey<T> key) {
        return modifiers.get(key);
    }

    /**
     * Returns the modifier table used by this scoring table.
     *
     * @return the modifier table
     */
    public ModifierTable getModifiers() {
        return modifiers;
    }

    /**
     * Returns the current prestige points.
     *
     * @return the prestige points
     */
    public PrestigePoint getPrestigePoints() {
        return prestigePoints;
    }

    /**
     * Returns the current food points.
     *
     * @return the food points
     */
    public FoodPoint getFoodPoints() {
        return foodPoints;
    }

    /**
     * Adds the specified prestige points to the current total.
     *
     * @param point the prestige points to add
     */
    public void addPrestigePoints(PrestigePoint point) {
        this.prestigePoints.add(point);
    }

    /**
     * Adds the specified food points to the current total.
     *
     * @param food the food points to add
     */
    public void addFoodPoints(FoodPoint food) {
        this.foodPoints.add(food);
    }

    /**
     * Returns the total number of characters owned across all character types.
     *
     * @return the total number of characters
     */
    public int getTotalCharacters() {
        int total = 0;
        for (Integer count : numOfCharacters.values()) {
            total += count;
        }
        return total;
    }

    /**
     * Returns the number of characters owned for the specified type.
     *
     * @param type the character type
     * @return the number of characters of the given type
     */
    public Integer getNumOfCharacters(CharacterType type) {
        return numOfCharacters.get(type);
    }

    /**
     * Increments the number of characters owned for the specified type by one.
     *
     * @param type the character type to increment
     */
    public void incrementCharacters(CharacterType type) {
        numOfCharacters.computeIfAbsent(type, t -> 0);
        numOfCharacters.put(type, numOfCharacters.get(type) + 1);
    }

    /**
     * Increments the number of inventions owned for the specified type by one.
     *
     * @param invention the invention type to increment
     */
    public void incrementInventions(Invention invention) {
        numOfInventions.computeIfAbsent(invention, i -> 0);
        numOfInventions.put(invention, numOfInventions.get(invention) + 1);
    }

    /**
     * Returns the number of owned inventions of the specified type.
     *
     * @param invention the invention type
     * @return the number of inventions of the given type, or {@code 0} if none are present
     */
    public Integer getNumOfInventions(Invention invention) {
        return numOfInventions.getOrDefault(invention, 0);
    }

    /**
     * Returns the map containing the number of characters for each type.
     *
     * @return the character count map
     */
    public Map<CharacterType, Integer> getNumOfCharactersMap() {
        return numOfCharacters;
    }

    /**
     * Returns the map containing the number of inventions for each type.
     *
     * @return the invention count map
     */
    public Map<Invention, Integer> getNumOfInventionsMap() {
        return numOfInventions;
    }
}