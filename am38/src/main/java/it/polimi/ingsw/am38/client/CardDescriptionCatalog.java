package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.EnumMap;
import java.util.Map;

public final class CardDescriptionCatalog {

    private static final Map<CardId, String> DESCRIPTIONS = new EnumMap<>(CardId.class);

    private CardDescriptionCatalog() {}

    public static String getDescription(CardId id) {
        return DESCRIPTIONS.computeIfAbsent(id, CardDescriptionCatalog::buildDescription);
    }

    // ================= CORE =================

    private static String buildDescription(CardId id) {

        if (id == CardId.TEST_UNIT) return "Test";

        String era = "E" + CardId.getEra(id);

        if (CardId.isBuilding(id)) {
            return buildBuilding(id, era);
        }

        String base = getIcon(id) + " " + getTypeName(id) + " " + era;
        StringBuilder attrs = new StringBuilder();

        // ==== CHARACTER ATTRIBUTES ====

        CharacterType type = CardId.getCharacterType(id);

        if (type == CharacterType.BUILDER) {
            attrs.append(" | 🍖 -").append(CardId.getBuildingDiscountPoint(id));
            attrs.append(" → ⭐ ").append(CardId.getBuilderPrestigePoint(id));
        }

        if (type == CharacterType.SHAMAN) {
            attrs.append(" | ✨ ").append(CardId.getShamannStars(id));
        }

        if (type == CharacterType.HUNTER) {
            boolean bonus = Boolean.TRUE.equals(CardId.getHunterBonus(id));
            attrs.append(bonus ? " | bonus" : " | no-bonus");
        }

        if (type == CharacterType.INVENTOR) {
            attrs.append(" | tech: ").append(CardId.getInvention(id));
        }

        // ==== EVENT ====
        if (CardId.isEvent(id)) {
            attrs.append(" | ").append(CardId.buildEventDescription(id));
        }

        return base + attrs;
    }

    // ================= BUILDINGS =================

    private static final Map<CardId, String> BUILDING_EFFECTS = Map.ofEntries(
        Map.entry(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW_COST_5_PRESTIGE_2, "ritual ⚡ → immune"),
        Map.entry(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3, "end turn → +1🍖"),
        Map.entry(CardId.BUILDING_E1_CHARACTER_SET_ONDRAW_COST_4_PRESTIGE_3, "draw → set character = +5🍖"),
        Map.entry(CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4, "draw → couple of ️⚙️ = +3🍖"),
        Map.entry(CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3, "starvation ⚡ → -1🍖 times 🎨"),
        Map.entry(CardId.BUILDING_E1_PICKER_COUNTER_STARVATION_COST_4_PRESTIGE_4, "starvation ⚡ → -1🍖 times 🧺"),

        Map.entry(CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4, "endgame → 👷 double ⭐"),
        Map.entry(CardId.BUILDING_E2_SET_CHARACTER_ENDGAME_COST_5_PRESTIGE_6, "endgame → +6⭐ times set characters"),
        Map.entry(CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW_COST_7, "ritual ⚡ → double bonus"),
        Map.entry(CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4, "ritual ⚡ → +3✨"),
        Map.entry(CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4, "starvation ⚡ → -1🍖 times ⚙️"),
        Map.entry(CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2, "hunting ⚡ → +1🍖 +1⭐ times 🏹"),
        Map.entry(CardId.BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6, "painting ⚡ → +1🍖 times 🎨"),

        Map.entry(CardId.BUILDING_E3_PRESTIGE_ENDGAME_COST_10, "endgame → +25⭐"),
        Map.entry(CardId.BUILDING_E3_INVENTOR_ENDGAME_COST_6_PRESTIGE_6, "endgame → +2⭐ times ⚙️"),
        Map.entry(CardId.BUILDING_E3_ARTIST_ENDGAME_COST_7_PRESTIGE_4, "endgame → +4⭐ times 🎨"),
        Map.entry(CardId.BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6, "endgame → +4⭐ times 🧺"),
        Map.entry(CardId.BUILDING_E3_HUNTER_ENDGAME_COST_8_PRESTIGE_8, "endgame → +3⭐ times 🏹"),
        Map.entry(CardId.BUILDING_E3_BUILDER_ENDGAME_COST_6_PRESTIGE_3, "endgame → +4⭐ times 👷"),
        Map.entry(CardId.BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4, "endgame → +4⭐ times 🧙"),
        Map.entry(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3, "draw → +1 upper card")
    );

    private static String buildBuilding(CardId id, String era) {
        String effect = BUILDING_EFFECTS.getOrDefault(id, "effect");
        int prestige = CardId.getBuildingPrestige(id);

        int cost = CardId.getBuildingFoodCost(id);

        return "🏠 Building " + era +
                " | -" + cost + "🍖" +
                " | +" + prestige + "⭐" +
                " | " + effect;
    }

    // ================= HELPERS =================

    private static String getTypeName(CardId id) {
        String name = id.name();

        if (name.startsWith("BUILDER")) return "Builder";
        if (name.startsWith("SHAMAN")) return "Shaman";
        if (name.startsWith("HUNTER")) return "Hunter";
        if (name.startsWith("ARTIST")) return "Artist";
        if (name.startsWith("PICKER")) return "Picker";
        if (name.startsWith("INVENTOR")) return "Inventor";
        if (name.startsWith("EVENT")) return "Event";

        return "";
    }

    private static String getIcon(CardId id) {
        String name = id.name();

        if (name.startsWith("BUILDER")) return "👷";
        if (name.startsWith("SHAMAN")) return "🧙";
        if (name.startsWith("HUNTER")) return "🏹";
        if (name.startsWith("ARTIST")) return "🎨";
        if (name.startsWith("PICKER")) return "🧺";
        if (name.startsWith("INVENTOR")) return "⚙️";
        if (name.startsWith("EVENT")) return "⚡";
        return "";
    }

    private static String extractEventType(String name) {
        if (name.contains("HUNTING")) return "hunt";
        if (name.contains("SHAMANIC_RITUAL")) return "ritual";
        if (name.contains("CAVE_PAINTING")) return "painting";
        if (name.contains("STARVATION")) return "starvation";
        return "event";
    }
}