package it.polimi.ingsw.am38.board.playerHand;

public class ModifierKey<T> {
    private final String name;
    private final Class<T> type;

    private ModifierKey(String name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    // Chiavi attributi scoring table
    public static final ModifierKey<Integer> SHAMANIC_RITUAL_MULTIPLIER = new ModifierKey<>("SHAMANIC_RITUAL_MULTIPLIER", Integer.class);
    public static final ModifierKey<Boolean> SHAMAN_IMMUNITY = new ModifierKey<>("SHAMAN_IMMUNITY", Boolean.class);
    public static final ModifierKey<Integer> SHAMAN_STARS =  new ModifierKey<>("SHAMAN_STARS", Integer.class);
    public static final ModifierKey<Boolean> EXTRA_CARD = new ModifierKey<>("EXTRA_CARD", Boolean.class);
    public static final ModifierKey<Boolean> IS_INVENTOR = new ModifierKey<>("IS_INVENTOR", Boolean.class);
    public static final ModifierKey<Integer> SET_CHARACTER_COUNTER = new ModifierKey<>("SET_CHARACTER_COUNTER", Integer.class);
    public static final ModifierKey<Integer> BUILDER_PRESTIGE_POINT = new ModifierKey<>("BUILDER_PRESTIGE_POINT", Integer.class);
    public static final ModifierKey<Boolean> EXTRA_FOOD_ON_BIDDING_TRAIL = new ModifierKey<>("EXTRA_FOOD_ON_BIDDING_TRAIL", Boolean.class);
    public static final ModifierKey<PrestigePoint> BONUS_BUILDING_ENDGAME = new ModifierKey<>("BONUS_BUILDING_ENDGAME", PrestigePoint.class);

    public Class<T> getType() {
        return type;
    }

    @Override
    public String toString() {
        return name;
    }
}
