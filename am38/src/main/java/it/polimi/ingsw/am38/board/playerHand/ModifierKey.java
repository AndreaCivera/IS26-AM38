package it.polimi.ingsw.am38.board.playerHand;

public class ModifierKey<T> {
    private final String name;
    private final Class<T> type;

    public ModifierKey(String name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    public Class<T> getType() {
        return type;
    }

    @Override
    public String toString() {
        return name;
    }
}
