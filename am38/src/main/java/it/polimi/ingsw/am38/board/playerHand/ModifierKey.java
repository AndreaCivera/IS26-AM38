package it.polimi.ingsw.am38.board.playerHand;

public class ModifierKey<T> {
    private final String name;
    private final Class<T> type;

    private ModifierKey(String name, Class<T> type) {
        this.name = name;
        this.type = type;
    }

    // Chiavi attributi scoring table
    public static final ModifierKey<Integer> SHAMANICRITUALMULTIPLIER = new ModifierKey<>("SHAMANICRITUALMULTIPLIER", Integer.class);
    public static final ModifierKey<Boolean> SHAMANNIMMUNITY = new ModifierKey<>("SHAMANNIMMUNITY", Boolean.class);
    public static final ModifierKey<Integer> SHAMANSTARS =  new ModifierKey<>("SHAMANSTARS", Integer.class);
    public static final ModifierKey<Boolean> EXTRACARD = new ModifierKey<>("EXTRACARD", Boolean.class);
    public static final ModifierKey<Boolean> ISINVENTOR = new ModifierKey<>("ISINVENTOR", Boolean.class);
    public static final ModifierKey<Integer> SETCHARACTERCOUNTER = new ModifierKey<>("SETCHARACTERCOUNTER", Integer.class);
    public static final ModifierKey<Integer> BUILDERDISCOUNT = new ModifierKey<>("BUILDERDISCOUNT", Integer.class);
    public static final ModifierKey<Boolean> EXTRAFOODONBIDDINGTRAIL = new ModifierKey<>("EXTRAFOODONBIDDINGTRAIL", Boolean.class);
    public static final ModifierKey<PrestigePoint> BONUSBUILDINGENDGAME = new ModifierKey<>("BONUSBUILDINGENDGAME", PrestigePoint.class);
    public static final ModifierKey<PrestigePoint> BUILDERSENDGAMEBONUS = new ModifierKey<>("BUILDERSENDGAMEBONUS", PrestigePoint.class);

    public Class<T> getType() {
        return type;
    }

    @Override
    public String toString() {
        return name;
    }
}
