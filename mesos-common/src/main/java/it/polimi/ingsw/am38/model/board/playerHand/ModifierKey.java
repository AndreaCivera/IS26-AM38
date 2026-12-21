package it.polimi.ingsw.am38.model.board.playerHand;

/**
 * Represents a typed key used to identify modifiers or attributes.
 * <p>
 * Each key has a name and an associated value type, allowing modifier values
 * to be stored and retrieved in a type-safe way.
 * </p>
 *
 * @param <T> the type of value associated with this key
 */
public class ModifierKey<T> {

    /**
     * The name of the modifier key.
     */
    private final String name;

    /**
     * The type of value associated with this key.
     */
    private final Class<T> type;

    /**
     * Creates a new modifier key with the specified name and value type.
     *
     * @param name the name of the key
     * @param type the class representing the type of value associated with the key
     */
    private ModifierKey(String name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    /**
     * Modifier key representing the multiplier applied to shamanic ritual effects.
     */
    public static final ModifierKey<Integer> SHAMANICRITUALMULTIPLIER =
            new ModifierKey<>("SHAMANICRITUALMULTIPLIER", Integer.class);

    /**
     * Modifier key indicating whether shaman immunity is active.
     */
    public static final ModifierKey<Boolean> SHAMANIMMUNITY =
            new ModifierKey<>("SHAMANIMMUNITY", Boolean.class);

    /**
     * Modifier key representing the number of shaman stars.
     */
    public static final ModifierKey<Integer> SHAMANSTARS =
            new ModifierKey<>("SHAMANSTARS", Integer.class);

    /**
     * Modifier key indicating whether an extra card can be drawn.
     */
    public static final ModifierKey<Boolean> EXTRACARD =
            new ModifierKey<>("EXTRACARD", Boolean.class);

    /**
     * Modifier key indicating whether the player is considered an inventor.
     */
    public static final ModifierKey<Boolean> ISINVENTOR =
            new ModifierKey<>("ISINVENTOR", Boolean.class);

    /**
     * Modifier key indicating whether the character set bonus flag is active.
     */
    public static final ModifierKey<Boolean> SETCHARACTERFLAG =
            new ModifierKey<>("SETCHARACTERFLAG", Boolean.class);

    /**
     * Modifier key representing the discount applied to builders.
     */
    public static final ModifierKey<Integer> BUILDERDISCOUNT =
            new ModifierKey<>("BUILDERDISCOUNT", Integer.class);

    /**
     * Modifier key indicating whether extra food is granted on the bidding trail.
     */
    public static final ModifierKey<Boolean> EXTRAFOODONBIDDINGTRAIL =
            new ModifierKey<>("EXTRAFOODONBIDDINGTRAIL", Boolean.class);

    /**
     * Modifier key representing the endgame prestige bonus granted by buildings.
     */
    public static final ModifierKey<PrestigePoint> BONUSBUILDINGENDGAME =
            new ModifierKey<>("BONUSBUILDINGENDGAME", PrestigePoint.class);

    /**
     * Modifier key representing the endgame bonus related to builders.
     */
    public static final ModifierKey<PrestigePoint> BUILDERSENDGAMEBONUS =
            new ModifierKey<>("BUILDERSENDGAMEBONUS", PrestigePoint.class);

    /**
     * Returns the type associated with this modifier key.
     *
     * @return the value type of the key
     */
    public Class<T> getType() {
        return type;
    }

    /**
     * Returns the name of this modifier key.
     *
     * @return the key name
     */
    @Override
    public String toString() {
        return name;
    }
}