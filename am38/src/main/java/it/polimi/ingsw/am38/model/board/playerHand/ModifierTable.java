package it.polimi.ingsw.am38.model.board.playerHand;

import java.util.HashMap;
import java.util.Map;

public class ModifierTable {
    private final Map<ModifierKey<?>, Object> map = new HashMap<>();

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

    public <T> void put(ModifierKey<T> key, T value) {
        map.put(key, key.getType().cast(value));
    }

    public <T> T get(ModifierKey<T> key) {
        return key.getType().cast(map.get(key));
    }
}
