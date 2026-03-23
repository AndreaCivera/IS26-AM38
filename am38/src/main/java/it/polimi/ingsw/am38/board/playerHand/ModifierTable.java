package it.polimi.ingsw.am38.board.playerHand;

import java.util.HashMap;
import java.util.Map;

public class ModifierTable {
    private final Map<ModifierKey<?>, Object> map = new HashMap<>();

    public ModifierTable() {
        map.put(ModifierKey.SHAMANICRITUALMULTIPLIER,0);
    }

    public <T> void put(ModifierKey<T> key, T value) {
        map.put(key, key.getType().cast(value));
    }

    public <T> T get(ModifierKey<T> key) {
        return key.getType().cast(map.get(key));
    }
}
