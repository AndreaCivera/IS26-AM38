package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.card.characters.CharacterType;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum CardId {

    // === ERA 1 ===
    BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0,
    BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3,
    BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2,
    BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1_5P,

    SHAMAN_E1_STAR_1,
    SHAMAN_E1_STAR_2,
    SHAMAN_E1_STAR_2_5P,
    SHAMAN_E1_STAR_1_4P,

    HUNTER_E1_NO_BONUS_MAN_3P,
    HUNTER_E1_NO_BONUS_BOY_3P,
    HUNTER_E1_NO_BONUS_MAN,
    HUNTER_E1_WITH_BONUS_BOY,
    HUNTER_E1_WITH_BONUS_MAN,

    ARTIST_E1_WOMAN_A,
    ARTIST_E1_WOMAN_B,
    ARTIST_E1_MAN_3P,
    ARTIST_E1_WOMAN_4P,
    ARTIST_E1_MAN,

    PICKER_E1_WOMAN,
    PICKER_E1_MAN,
    PICKER_E1_MAN_5P,
    PICKER_E1_WOMAN_3P,

    INVENTOR_E1_NAVIGATION,
    INVENTOR_E1_BAKERY,
    INVENTOR_E1_LEATHERWORKING,
    INVENTOR_E1_WEAPONRY,
    INVENTOR_E1_KNOTTING_4P,
    INVENTOR_E1_MUSIC_4P,
    INVENTOR_E1_POTTERY_4P,

    EVENT_E1_HUNTING,
    EVENT_E1_SHAMANIC_RITUAL,
    EVENT_E1_CAVE_PAINTING,
    EVENT_E1_STARVATION,

    // === ERA 2 ===
    BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4,
    BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1,
    BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2_3P,
    BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3,

    SHAMAN_E2_STAR_1_5P,
    SHAMAN_E2_STAR_2_A,
    SHAMAN_E2_STAR_2_B,
    SHAMAN_E2_STAR_2_5P,

    HUNTER_E2_NO_BONUS_BOY,
    HUNTER_E2_NO_BONUS_MAN,
    HUNTER_E2_WITH_BONUS_BOY_3P,
    HUNTER_E2_WITH_BONUS_MAN,
    HUNTER_E2_WITH_BONUS_BOY_4P,
    HUNTER_E2_NO_BONUS_MAN_5P,

    ARTIST_E2_WOMAN,
    ARTIST_E2_MAN_A,
    ARTIST_E2_MAN_B,
    ARTIST_E2_WOMAN_3P,

    PICKER_E2_WOMAN,
    PICKER_E2_MAN_3P,
    PICKER_E2_WOMAN_4P,
    PICKER_E2_MAN_5P,

    INVENTOR_E2_TOYMAKING,
    INVENTOR_E2_POTTERY,
    INVENTOR_E2_LEATHERWORKING,
    INVENTOR_E2_MUSIC,
    INVENTOR_E2_KNOTTING,
    INVENTOR_E2_FISHING_4P,

    EVENT_E2_HUNTING,
    EVENT_E2_SHAMANIC_RITUAL,
    EVENT_E2_CAVE_PAINTING,
    EVENT_E2_STARVATION,

    // === ERA 3 ===
    BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5,
    BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3,
    BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2,
    BUILDER_E3_FOOD_MINUS_1_PRESTIGE_4_5P,

    SHAMAN_E3_STAR_2,
    SHAMAN_E3_STAR_3_A,
    SHAMAN_E3_STAR_3_B,
    SHAMAN_E3_STAR_2_3P,
    SHAMAN_E3_STAR_2_4P,

    HUNTER_E3_NO_BONUS_MAN,
    HUNTER_E3_NO_BONUS_BOY,
    HUNTER_E3_WITH_BONUS_MAN,
    HUNTER_E3_WITH_BONUS_BOY_5P,

    ARTIST_E3_MAN_5P,
    ARTIST_E3_WOMAN_A,
    ARTIST_E3_WOMAN_B,
    ARTIST_E3_MAN,

    PICKER_E3_WOMAN_5P,
    PICKER_E3_MAN_4P,
    PICKER_E3_WOMAN,

    INVENTOR_E3_TOYMAKING,
    INVENTOR_E3_BAKERY,
    INVENTOR_E3_FISHING,
    INVENTOR_E3_JEWELLERY,
    INVENTOR_E3_JEWELLERY_4P,
    INVENTOR_E3_NAVIGATION_3P,
    INVENTOR_E3_WEAPONRY_3P,

    EVENT_E3_HUNTING,
    EVENT_E3_SHAMANIC_RITUAL_FINAL,
    EVENT_E3_CAVE_PAINTING,
    EVENT_E3_STARVATION_FINAL,

    // === BUILDINGS ===
    BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW,
    BUILDING_E1_EXTRA_FOOD_ONDRAW,
    BUILDING_E1_CHARACTER_SET_ONDRAW,
    BUILDING_E1_COUPLE_INVENTORS_ONDRAW,
    BUILDING_E1_ARTIST_COUNTER_STARVATION,
    BUILDING_E1_PICKER_COUNTER_STARVATION,

    BUILDING_E2_DOUBLE_BUILDER_ENDGAME,
    BUILDING_E2_SET_CHARACTER_ENDGAME,
    BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW,
    BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW,
    BUILDING_E2_INVENTOR_COUNTER_STARVATION,
    BUILDING_E2_HUNTING_EVENT,
    BUILDING_E2_CAVE_PAINTING_EVENT,

    BUILDING_E3_PRESTIGE_ENDGAME,
    BUILDING_E3_INVENTOR_ENDGAME,
    BUILDING_E3_ARTIST_ENDGAME,
    BUILDING_E3_PICKER_ENDGAME,
    BUILDING_E3_HUNTER_ENDGAME,
    BUILDING_E3_BUILDER_ENDGAME,
    BUILDING_E3_SHAMAN_ENDGAME,
    BUILDING_E3_EXTRA_CARD_ONDRAW,

    TEST_UNIT;

    /* =======================
       STATIC CLASSIFICATIONS
       ======================= */

    private static final Set<CardId> CHARACTER_CARDS;
    private static final Set<CardId> EVENT_CARDS;
    private static final Set<CardId> BUILDING_CARDS;

    static {
        EnumSet<CardId> characters = EnumSet.noneOf(CardId.class);
        EnumSet<CardId> events = EnumSet.noneOf(CardId.class);
        EnumSet<CardId> buildings = EnumSet.noneOf(CardId.class);

        for (CardId cardId : values()) {
            String name = cardId.name();

            if (name.startsWith("EVENT_")) {
                events.add(cardId);
            } else if (name.startsWith("BUILDING_")) {
                buildings.add(cardId);
            } else if (!name.equals("TEST_UNIT")) {
                // tutto ciò che non è EVENT o BUILDING è un CHARACTER
                characters.add(cardId);
            }
        }

        CHARACTER_CARDS = Collections.unmodifiableSet(characters);
        EVENT_CARDS = Collections.unmodifiableSet(events);
        BUILDING_CARDS = Collections.unmodifiableSet(buildings);
    }

    /* =======================
       PUBLIC ACCESS METHODS
       ======================= */

    public static Set<CardId> getCharacterCards() {
        return CHARACTER_CARDS;
    }

    public static Set<CardId> getEventCards() {
        return EVENT_CARDS;
    }

    public static Set<CardId> getBuildingCards() {
        return BUILDING_CARDS;
    }

    /* =======================
       UTILITY CHECK METHODS
       ======================= */

    public static boolean isCharacter(CardId cardId) {
        return CHARACTER_CARDS.contains(cardId);
    }

    public static boolean isEvent(CardId cardId) {
        return EVENT_CARDS.contains(cardId);
    }

    public static boolean isBuilding(CardId cardId) {
        return BUILDING_CARDS.contains(cardId);
    }

    public static CharacterType getCharacterType(CardId cardId) {
        if (!isCharacter(cardId)) {
            return null; // oppure lancia eccezione se preferisci
        }

        String name = cardId.name();

        if (name.startsWith("BUILDER")) return CharacterType.BUILDER;
        if (name.startsWith("SHAMAN")) return CharacterType.SHAMAN;
        if (name.startsWith("HUNTER")) return CharacterType.HUNTER;
        if (name.startsWith("ARTIST")) return CharacterType.ARTIST;
        if (name.startsWith("PICKER")) return CharacterType.PICKER;
        if (name.startsWith("INVENTOR")) return CharacterType.INVENTOR;

        throw new IllegalArgumentException("Tipo personaggio non riconosciuto per: " + cardId);
    }


    public static Invention getInvention(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.INVENTOR) {
            return null;
        }

        String name = cardId.name();

        String[] parts = name.split("_");

        try {
            return Invention.valueOf(parts[2]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Errore mapping CardId → Invention: " + cardId, e);
        }
    }

    public static Integer getBuildingDiscountPoint(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.BUILDER) {
            return null;
        }

        String name = cardId.name();

        String[] parts = name.split("_");


        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("MINUS") && i + 1 < parts.length) {
                try {
                    return Integer.parseInt(parts[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Errore parsing FOOD_MINUS per: " + cardId, e
                    );
                }
            }
        }
        return 0;
    }

    public static Integer getBuilderPrestigePoint(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.BUILDER) {
            return null;
        }

        String name = cardId.name();

        String[] parts = name.split("_");


        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("PRESTIGE") && i + 1 < parts.length) {
                try {
                    return Integer.parseInt(parts[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Errore parsing PRESTIGE per: " + cardId, e
                    );
                }
            }
        }
        return 0;
    }

    public static Integer getShamannStars(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.SHAMAN) {
            return null;
        }
        String name = cardId.name();

        String[] parts = name.split("_");


        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("STAR") && i + 1 < parts.length) {
                try {
                    return Integer.parseInt(parts[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Errore parsing STAR per: " + cardId, e
                    );
                }
            }
        }
        return 0;
    }

    public static Boolean getHunterBonus(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.HUNTER) {
            return null;
        }
        return cardId.name().contains("WITH");
    }

    public static int getEra(CardId cardId) {
        String[] parts = cardId.name().split("_");

        for (String part : parts) {
            // deve essere tipo "E1", "E2", "E3"
            if (part.length() >= 2 && part.charAt(0) == 'E' && Character.isDigit(part.charAt(1))) {
                return Integer.parseInt(part.substring(1));
            }
        }

        throw new IllegalArgumentException("ERA non trovata per: " + cardId);
    }


    public static int getBuildingFoodCost(CardId cardId) {
        if (!isBuilding(cardId)) {
            throw new IllegalArgumentException("Non è un building: " + cardId);
        }

        switch (cardId) {

            // ===== ERA 1 =====
            case BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW -> { return 2; }
            case BUILDING_E1_EXTRA_FOOD_ONDRAW -> { return 3; }
            case BUILDING_E1_CHARACTER_SET_ONDRAW -> { return 4; }
            case BUILDING_E1_COUPLE_INVENTORS_ONDRAW -> { return 3; }
            case BUILDING_E1_ARTIST_COUNTER_STARVATION -> { return 5; }
            case BUILDING_E1_PICKER_COUNTER_STARVATION -> { return 4; }

            // ===== ERA 2 =====
            case BUILDING_E2_DOUBLE_BUILDER_ENDGAME -> { return 6; }
            case BUILDING_E2_SET_CHARACTER_ENDGAME -> { return 5; }
            case BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW -> { return 7; }
            case BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW -> { return 6; }
            case BUILDING_E2_INVENTOR_COUNTER_STARVATION -> { return 7; }
            case BUILDING_E2_HUNTING_EVENT -> { return 7; }
            case BUILDING_E2_CAVE_PAINTING_EVENT -> { return 5; }

            // ===== ERA 3 =====
            case BUILDING_E3_PRESTIGE_ENDGAME -> { return 10; }
            case BUILDING_E3_INVENTOR_ENDGAME -> { return 6; }
            case BUILDING_E3_ARTIST_ENDGAME -> { return 7; }
            case BUILDING_E3_PICKER_ENDGAME -> { return 6; }
            case BUILDING_E3_HUNTER_ENDGAME -> { return 8; }
            case BUILDING_E3_BUILDER_ENDGAME -> { return 3; }
            case BUILDING_E3_SHAMAN_ENDGAME -> { return 7; }
            case BUILDING_E3_EXTRA_CARD_ONDRAW -> { return 9; }

            default -> throw new IllegalArgumentException("Costo non definito per: " + cardId);
        }
    }
}
