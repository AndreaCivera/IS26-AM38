package it.polimi.ingsw.am38.board.playerHand;

public class ModifierKey<T> {
    private final String name;
    private final Class<T> type;

    private ModifierKey(String name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    // Chiavi attributi scoring table
    public static final ModifierKey<Integer> SHAMANICRITUALMULTIPLIER   = new ModifierKey<>("SHAMANICRITUALMULTIPLIER", Integer.class);
    public static final ModifierKey<Integer> SHAMANSTARS   = new ModifierKey<>("SHAMANSTARS", Integer.class);
    public static final ModifierKey<Boolean> ACTIVE = new ModifierKey<>("ACTIVE", Boolean.class);

    public Class<T> getType() {
        return type;
    }

    @Override
    public String toString() {
        return name;
    }
}
