package it.polimi.ingsw.am38.board.playerHand;

import java.util.HashMap;
import java.util.Map;

public class ModifierTable {
    private final Map<ModifierKey<?>, Object> map = new HashMap<>();

    public ModifierTable() {
        map.put(ModifierKey.SHAMANIC_RITUAL_MULTIPLIER, 1);
        map.put(ModifierKey.EXTRA_CARD, false);
        map.put(ModifierKey.BUILDER_PRESTIGE_POINT, new PrestigePoint(0));
        map.put(ModifierKey.IS_INVENTOR, false);
        map.put(ModifierKey.SHAMAN_STARS, 0);
        map.put(ModifierKey.EXTRA_FOOD_ON_BIDDING_TRAIL, false);
        map.put(ModifierKey.SHAMAN_IMMUNITY, false);
        map.put(ModifierKey.SET_CHARACTER_COUNTER, 0);
        map.put(ModifierKey.BONUS_BUILDING_ENDGAME, new PrestigePoint(0));
    }

    public <T> void put(ModifierKey<T> key, T value) {
        map.put(key, key.getType().cast(value));
    }

    public <T> T get(ModifierKey<T> key) {
        return key.getType().cast(map.get(key));
    }
        //nota: mi serve il cast perché in realtà get mi restitiuisce Object

}
