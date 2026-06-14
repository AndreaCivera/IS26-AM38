package it.polimi.ingsw.am38.model.board.playerHand;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores and manages modifier values associated with {@link ModifierKey} objects.
 * <p>
 * This class provides a type-safe way to store and retrieve modifiers used
 * during gameplay or scoring. Each modifier is identified by a
 * {@link ModifierKey} and associated with a value of the corresponding type.
 * </p>
 *
 * <p>
 * The table is initialized with default values for all supported modifiers.
 * </p>
 */
public class ModifierTable {

    /**
     * Internal mapping between modifier keys and their associated values.
     */
    private final Map<ModifierKey<?>, Object> map = new HashMap<>();

    /**
     * Creates a new modifier table and initializes all supported modifiers
     * with their default values.
     */
    public ModifierTable() {
        map.put(ModifierKey.SHAMANICRITUALMULTIPLIER, 1);
        map.put(ModifierKey.EXTRACARD, false);
        map.put(ModifierKey.BUILDERDISCOUNT, 0);
        map.put(ModifierKey.ISINVENTOR, false);
        map.put(ModifierKey.SHAMANSTARS, 0);
        map.put(ModifierKey.EXTRAFOODONBIDDINGTRAIL, false);
        map.put(ModifierKey.SHAMANIMMUNITY, false);
        map.put(ModifierKey.SETCHARACTERFLAG, false);
        map.put(ModifierKey.BONUSBUILDINGENDGAME, new PrestigePoint(0));
        map.put(ModifierKey.BUILDERSENDGAMEBONUS, new PrestigePoint(0));
    }

    /**
     * Associates the specified value with the given modifier key.
     * <p>
     * The value is cast to the type declared by the key before being stored.
     * </p>
     *
     * @param key the modifier key
     * @param value the value to associate with the key
     * @param <T> the type of the value associated with the key
     */
    public <T> void put(ModifierKey<T> key, T value) {
        map.put(key, key.getType().cast(value));
    }

    /**
     * Returns the value associated with the given modifier key.
     *
     * @param key the modifier key
     * @param <T> the type of the value associated with the key
     * @return the value associated with the key
     */
    public <T> T get(ModifierKey<T> key) {
        return key.getType().cast(map.get(key));
    }
}