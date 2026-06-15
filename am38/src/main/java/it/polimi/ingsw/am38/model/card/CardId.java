package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.*;

/**
 * Enumeration of all card identifiers in the game.
 * <p>
 * Each card ID uniquely identifies a specific card and encodes information about its type
 * (character, event, or building), era, and specific properties. Utility methods allow extraction
 * of card metadata from the ID name.
 */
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

    EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1,
    EVENT_E1_SHAMANIC_RITUAL_BONUS_5_MALUS_3,
    EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1,
    EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1,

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

    EVENT_E2_HUNTING_FOOD_1_PRESTIGE_2,
    EVENT_E2_SHAMANIC_RITUAL_BONUS_10_MALUS_5,
    EVENT_E2_CAVE_PAINTING_ARTIST_1_MALUS_2_BONUS_2,
    EVENT_E2_STARVATION_FOOD_1_PRESTIGE_2,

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

    EVENT_E3_HUNTING_FOOD_1_PRESTIGE_3,
    EVENT_E3_SHAMANIC_RITUAL_FINAL_BONUS_15_MALUS_7,
    EVENT_E3_CAVE_PAINTING_ARTIST_2_MALUS_2_BONUS_3,
    EVENT_E3_STARVATION_FINAL_FOOD_1_PRESTIGE_3,

    // === BUILDINGS ===
    BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW_COST_5_PRESTIGE_2,
    BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3,
    BUILDING_E1_CHARACTER_SET_ONDRAW_COST_4_PRESTIGE_3,
    BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4,
    BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3,
    BUILDING_E1_PICKER_COUNTER_STARVATION_COST_4_PRESTIGE_4,

    BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4,
    BUILDING_E2_SET_CHARACTER_ENDGAME_COST_5_PRESTIGE_6,
    BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW_COST_7, //NO PRESTIGE
    BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4,
    BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4,
    BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2,
    BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6,

    BUILDING_E3_PRESTIGE_ENDGAME_COST_10, //NO PRESTIGE
    BUILDING_E3_INVENTOR_ENDGAME_COST_6_PRESTIGE_6,
    BUILDING_E3_ARTIST_ENDGAME_COST_7_PRESTIGE_4,
    BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6,
    BUILDING_E3_HUNTER_ENDGAME_COST_8_PRESTIGE_8,
    BUILDING_E3_BUILDER_ENDGAME_COST_6_PRESTIGE_3,
    BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4,
    BUILDING_E3_EXTRA_CARD_ONDRAW_COST_0_PRESTIGE_3,

    TEST_UNIT;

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

    /**
     * Checks whether the given card ID corresponds to a character card.
     *
     * @param cardId the card ID to check
     * @return {@code true} if the card is a character, {@code false} otherwise
     */
    public static boolean isCharacter(CardId cardId) {
        return CHARACTER_CARDS.contains(cardId);
    }

    /**
     * Checks whether the given card ID corresponds to an event card.
     *
     * @param cardId the card ID to check
     * @return {@code true} if the card is an event, {@code false} otherwise
     */
    public static boolean isEvent(CardId cardId) {
        return EVENT_CARDS.contains(cardId);
    }

    /**
     * Checks whether the given card ID corresponds to a building card.
     *
     * @param cardId the card ID to check
     * @return {@code true} if the card is a building, {@code false} otherwise
     */
    public static boolean isBuilding(CardId cardId) {
        return BUILDING_CARDS.contains(cardId);
    }

    /**
     * Extracts the character type from a character card ID.
     *
     * @param cardId the card ID to extract from
     * @return the character type, or {@code null} if the card is not a character
     * @throws IllegalArgumentException if the card ID is a character but the type is unknown
     */
    public static CharacterType getCharacterType(CardId cardId) {
        if (!isCharacter(cardId)) {
            return null;
        }

        String name = cardId.name();

        if (name.startsWith("BUILDER")) return CharacterType.BUILDER;
        if (name.startsWith("SHAMAN")) return CharacterType.SHAMAN;
        if (name.startsWith("HUNTER")) return CharacterType.HUNTER;
        if (name.startsWith("ARTIST")) return CharacterType.ARTIST;
        if (name.startsWith("PICKER")) return CharacterType.PICKER;
        if (name.startsWith("INVENTOR")) return CharacterType.INVENTOR;

        throw new IllegalArgumentException("Unknown character type for: " + cardId);
    }

    /**
     * Extracts the invention symbol from an Inventor character card ID.
     *
     * @param cardId the card ID to extract from
     * @return the invention type, or {@code null} if the card is not an inventor
     * @throws IllegalArgumentException if the invention cannot be parsed from the ID
     */
    public static Invention getInvention(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.INVENTOR) {
            return null;
        }

        String name = cardId.name();

        String[] parts = name.split("_");

        try {
            return Invention.valueOf(parts[2]);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error mapping CardId to Invention: " + cardId, e);
        }
    }

    /**
     * Extracts the building discount food cost from a Builder character card ID.
     *
     * @param cardId the card ID to extract from
     * @return the food discount amount, or 0 if the card is not a builder
     */
    public static Integer getBuildingDiscountPoint(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.BUILDER) {
            return 0;
        }

        String name = cardId.name();

        String[] parts = name.split("_");


        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("MINUS") && i + 1 < parts.length) {
                try {
                    return Integer.parseInt(parts[i + 1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Error parsing FOOD_MINUS for: " + cardId, e);
                }
            }
        }
        return 0;
    }

    /**
     * Extracts the prestige point bonus from a Builder character card ID.
     *
     * @param cardId the card ID to extract from
     * @return the prestige points, or {@code null} if the card is not a builder
     */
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
                    throw new IllegalArgumentException("Error parsing PRESTIGE for: " + cardId, e);
                }
            }
        }
        return 0;
    }

    /**
     * Extracts the number of religion stars from a Shaman character card ID.
     *
     * @param cardId the card ID to extract from
     * @return the number of stars, or {@code null} if the card is not a shaman
     */
    public static Integer getShamansStars(CardId cardId) {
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
                    throw new IllegalArgumentException("Error parsing STAR for: " + cardId, e);
                }
            }
        }
        return 0;
    }

    /**
     * Determines whether a Hunter character card grants an immediate food bonus.
     *
     * @param cardId the card ID to check
     * @return {@code true} if the hunter grants an immediate bonus, {@code false} otherwise,
     *         or {@code null} if the card is not a hunter
     */
    public static Boolean getHunterBonus(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.HUNTER) {
            return null;
        }
        return cardId.name().contains("WITH");
    }

    /**
     * Extracts the era from any card ID.
     *
     * @param cardId the card ID to extract from
     * @return the era number (1, 2, or 3)
     * @throws IllegalArgumentException if the era cannot be found in the card ID
     */
    public static int getEra(CardId cardId) {
        String[] parts = cardId.name().split("_");

        for (String part : parts) {
            // deve essere tipo "E1", "E2", "E3"
            if (part.length() >= 2 && part.charAt(0) == 'E' && Character.isDigit(part.charAt(1))) {
                return Integer.parseInt(part.substring(1));
            }
        }

        throw new IllegalArgumentException("ERA not found for: " + cardId);
    }

    /**
     * Extracts the food cost to build from a Building card ID.
     *
     * @param cardId the card ID to extract from
     * @return the food cost required to build this building
     * @throws IllegalArgumentException if the card is not a building or the cost is not defined
     */
    public static int getBuildingFoodCost(CardId cardId) {
        if (!isBuilding(cardId)) {
            throw new IllegalArgumentException("Not a building: " + cardId);
        }

        String[] parts = cardId.name().split("_");

        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("COST") && i + 1 < parts.length) {
                return Integer.parseInt(parts[i + 1]);
            }
        }
        throw new IllegalArgumentException("Cost not defined for: " + cardId);
    }

    /**
     * Extracts the prestige point bonus from a Building card ID.
     *
     * @param id the card ID to extract from
     * @return the prestige points granted at the end of game, or 0 if none
     */
    public static Integer getBuildingPrestige(CardId id) {
        String[] parts = id.name().split("_");

        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("PRESTIGE")) {
                if (i + 1 >= parts.length) {
                    return 0;
                }

                String value = parts[i + 1];

                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return 0;
                }
            }
        }

        return 0;
    }

    /**
     * Builds a localized description of an event card from its card ID.
     *
     * @param id the event card ID
     * @return a human-readable event description
     */
    public static String buildEventDescription(CardId id) {

        String name = id.name();

        if (name.contains("HUNTING")) {
            return buildHuntingEvent(id);
        }

        if (name.contains("SHAMANIC_RITUAL")) {
            return buildRitualEvent(id);
        }

        if (name.contains("CAVE_PAINTING")) {
            return buildPaintingEvent(id);
        }

        if (name.contains("STARVATION")) {
            return buildStarvationEvent(id);
        }

        return "event";
    }

    /**
     * Builds the description for a Hunting event.
     *
     * @param id the Hunting event card ID
     * @return a formatted description of the hunting event
     */
    private static String buildHuntingEvent(CardId id) {
        int food = extractValue(id, "FOOD");
        int prestige = extractValue(id, "PRESTIGE");

        return "Hunting → +" + food + "🍖 +" + prestige + "⭐ per Hunter";
    }

    /**
     * Builds the description for a Shamanic Ritual event.
     *
     * @param id the Shamanic Ritual event card ID
     * @return a formatted description of the shamanic ritual event
     */
    private static String buildRitualEvent(CardId id) {
        int bonus = extractValue(id, "BONUS");
        int malus = extractValue(id, "MALUS");

        return "Ritual → max ⭐ +" + bonus + " | min ⭐ -" + malus;
    }

    /**
     * Builds the description for a Cave Painting event.
     *
     * @param id the Cave Painting event card ID
     * @return a formatted description of the cave painting event
     */
    private static String buildPaintingEvent(CardId id) {
        int artist = extractValue(id, "ARTIST");
        int bonus = extractValue(id, "BONUS");
        int malus = extractValue(id, "MALUS");

        return "Painting → 🎨 ≤ " + artist +
                ": -" + malus +
                " | 🎨 > " + artist +
                ": +" + bonus + " per 🎨";
    }

    /**
     * Builds the description for a Starvation event.
     *
     * @param id the Starvation event card ID
     * @return a formatted description of the starvation event
     */
    private static String buildStarvationEvent(CardId id) {
        int food = extractValue(id, "FOOD");
        int prestige = extractValue(id, "PRESTIGE");

        return "Starvation → -" + food + "🍖 -" + prestige + "⭐ per Character";
    }

    /**
     * Extracts a numeric value from a card ID by key.
     *
     * @param id the card ID to extract from
     * @param key the key to search for (e.g., "FOOD", "BONUS", "MALUS")
     * @return the value following the key, or 0 if not found
     */
    private static int extractValue(CardId id, String key) {
        String[] parts = id.name().split("_");

        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals(key)) {
                return Integer.parseInt(parts[i + 1]);
            }
        }
        return 0;
    }

    public boolean contains(String starvation) {
        if (starvation == null || starvation.isBlank()) {
            return false;
        }
        return this.name().toUpperCase().contains(starvation.toUpperCase());
    }

    public static boolean isExtraCard(CardId cardId) {
        return cardId != null && cardId.name().contains("EXTRA_CARD");
    }
}
