package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.*;

/**
 * Identifies every card available in the game.
 *
 * <p>Each enum value uniquely identifies a specific card and encodes information
 * in its name, such as card type, era and card-specific attributes. Utility methods
 * are provided to classify cards and extract metadata from their identifiers.</p>
 *
 * <p>Cards are grouped logically into character cards, event cards and building
 * cards. The grouping is inferred from the enum constant names during static
 * initialization.</p>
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
    BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3,

    TEST_UNIT;

    /**
     * Immutable set containing all card identifiers classified as character cards.
     */
    private static final Set<CardId> CHARACTER_CARDS;

    /**
     * Immutable set containing all card identifiers classified as event cards.
     */
    private static final Set<CardId> EVENT_CARDS;

    /**
     * Immutable set containing all card identifiers classified as building cards.
     */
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
                characters.add(cardId);
            }
        }

        CHARACTER_CARDS = Collections.unmodifiableSet(characters);
        EVENT_CARDS = Collections.unmodifiableSet(events);
        BUILDING_CARDS = Collections.unmodifiableSet(buildings);
    }

    /**
     * Indicates whether the specified card identifier represents a character card.
     *
     * @param cardId the card identifier to check
     * @return {@code true} if the card is a character card, {@code false} otherwise
     */
    public static boolean isCharacter(CardId cardId) {
        return CHARACTER_CARDS.contains(cardId);
    }

    /**
     * Indicates whether the specified card identifier represents an event card.
     *
     * @param cardId the card identifier to check
     * @return {@code true} if the card is an event card, {@code false} otherwise
     */
    public static boolean isEvent(CardId cardId) {
        return EVENT_CARDS.contains(cardId);
    }

    /**
     * Indicates whether the specified card identifier represents a building card.
     *
     * @param cardId the card identifier to check
     * @return {@code true} if the card is a building card, {@code false} otherwise
     */
    public static boolean isBuilding(CardId cardId) {
        return BUILDING_CARDS.contains(cardId);
    }

    /**
     * Extracts the character type from a character card identifier.
     *
     * @param cardId the card identifier to inspect
     * @return the character type, or {@code null} if the card is not a character card
     * @throws IllegalArgumentException if the card is classified as a character card
     *                                  but its type cannot be determined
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
     * Extracts the invention type from an inventor character card identifier.
     *
     * @param cardId the card identifier to inspect
     * @return the invention type, or {@code null} if the card is not an inventor card
     * @throws IllegalArgumentException if the invention cannot be parsed from the card identifier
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
     * Extracts the food discount provided by a builder card.
     *
     * @param cardId the card identifier to inspect
     * @return the food discount amount, or {@code 0} if the card is not a builder card
     * @throws IllegalArgumentException if the discount value cannot be parsed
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
     * Extracts the prestige points provided by a builder card.
     *
     * @param cardId the card identifier to inspect
     * @return the prestige points, or {@code null} if the card is not a builder card
     * @throws IllegalArgumentException if the prestige value cannot be parsed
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
     * Extracts the number of shaman stars from a shaman card.
     *
     * @param cardId the card identifier to inspect
     * @return the number of stars, or {@code null} if the card is not a shaman card
     * @throws IllegalArgumentException if the star value cannot be parsed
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
     * Indicates whether a hunter card grants an immediate bonus.
     *
     * @param cardId the card identifier to inspect
     * @return {@code true} if the hunter grants a bonus, {@code false} if it does not,
     *         or {@code null} if the card is not a hunter card
     */
    public static Boolean getHunterBonus(CardId cardId) {
        if (!isCharacter(cardId) || getCharacterType(cardId) != CharacterType.HUNTER) {
            return null;
        }
        return cardId.name().contains("WITH");
    }

    /**
     * Extracts the era from a card identifier.
     *
     * @param cardId the card identifier to inspect
     * @return the era number encoded in the card identifier
     * @throws IllegalArgumentException if the era cannot be found in the card identifier
     */
    public static int getEra(CardId cardId) {
        String[] parts = cardId.name().split("_");

        for (String part : parts) {
            if (part.length() >= 2 && part.charAt(0) == 'E' && Character.isDigit(part.charAt(1))) {
                return Integer.parseInt(part.substring(1));
            }
        }

        throw new IllegalArgumentException("ERA not found for: " + cardId);
    }

    /**
     * Extracts the food cost of a building card.
     *
     * @param cardId the building card identifier to inspect
     * @return the food cost required to build the building
     * @throws IllegalArgumentException if the card is not a building card or the cost is not defined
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
     * Extracts the prestige points encoded in a building card identifier.
     *
     * @param id the building card identifier to inspect
     * @return the prestige points granted by the building, or {@code 0} if none are encoded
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
     * Builds a human-readable description of an event card.
     *
     * @param id the event card identifier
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
     * Builds the description for a hunting event card.
     *
     * @param id the hunting event card identifier
     * @return the formatted hunting event description
     */
    private static String buildHuntingEvent(CardId id) {
        int food = extractValue(id, "FOOD");
        int prestige = extractValue(id, "PRESTIGE");

        return "Hunting → +" + food + "🍖 +" + prestige + "⭐ per Hunter";
    }

    /**
     * Builds the description for a shamanic ritual event card.
     *
     * @param id the shamanic ritual event card identifier
     * @return the formatted shamanic ritual event description
     */
    private static String buildRitualEvent(CardId id) {
        int bonus = extractValue(id, "BONUS");
        int malus = extractValue(id, "MALUS");

        return "Ritual → max ⭐ +" + bonus + " | min ⭐ -" + malus;
    }

    /**
     * Builds the description for a cave painting event card.
     *
     * @param id the cave painting event card identifier
     * @return the formatted cave painting event description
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
     * Builds the description for a starvation event card.
     *
     * @param id the starvation event card identifier
     * @return the formatted starvation event description
     */
    private static String buildStarvationEvent(CardId id) {
        int food = extractValue(id, "FOOD");
        int prestige = extractValue(id, "PRESTIGE");

        return "Starvation → -" + food + "🍖 -" + prestige + "⭐ per Character";
    }

    /**
     * Extracts a numeric value from a card identifier by searching for a key.
     *
     * @param id the card identifier to inspect
     * @param key the key whose following value must be extracted
     * @return the numeric value following the key, or {@code 0} if the key is not found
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

    /**
     * Indicates whether this card identifier name contains the specified text.
     *
     * <p>The comparison is case-insensitive. If the provided text is {@code null}
     * or blank, the method returns {@code false}.</p>
     *
     * @param starvation the text to search for in this card identifier name
     * @return {@code true} if this card identifier name contains the specified text,
     *         {@code false} otherwise
     */
    public boolean contains(String starvation) {
        if (starvation == null || starvation.isBlank()) {
            return false;
        }
        return this.name().toUpperCase().contains(starvation.toUpperCase());
    }

    /**
     * Indicates whether the specified card grants an extra-card effect.
     *
     * @param cardId the card identifier to inspect
     * @return {@code true} if the card identifier contains the extra-card marker,
     *         {@code false} otherwise
     */
    public static boolean isExtraCard(CardId cardId) {
        return cardId != null && cardId.name().contains("EXTRA_CARD");
    }
}