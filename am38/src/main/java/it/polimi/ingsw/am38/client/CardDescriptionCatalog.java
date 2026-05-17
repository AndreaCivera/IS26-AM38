package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.EnumMap;
import java.util.Map;

public final class CardDescriptionCatalog {

    private static final Map<CardId, String> DESCRIPTIONS = new EnumMap<>(CardId.class);

    static {
        for (CardId id : CardId.values()) {
            DESCRIPTIONS.put(id, buildDescription(id.name()));
        }
    }

    private CardDescriptionCatalog() {}

    public static String getDescription(CardId id) {
        return DESCRIPTIONS.getOrDefault(id, "???");
    }

    // ================= CORE =================

    private static String buildDescription(String name) {

        if (name.equals("TEST_UNIT")) return "Test";

        String era = extractEra(name);

        // BUILDING → gestione separata (più ricca)
        if (name.startsWith("BUILDING")) {
            return buildBuilding(name, era);
        }

        String base = extractTypeIcon(name) + " " + extractType(name) + " " + era;
        StringBuilder attrs = new StringBuilder();

        // FOOD
        if (name.contains("FOOD_MINUS_")) {
            int v = extractNumberAfter(name, "FOOD_MINUS_");
            attrs.append(" | 🍖 ").append(-v);
        }

        // PRESTIGE
        if (name.contains("PRESTIGE_")) {
            int v = extractNumberAfter(name, "PRESTIGE_");
            attrs.append(" → ⭐ ").append(v);
        }

        // STAR
        if (name.contains("STAR_")) {
            int v = extractNumberAfter(name, "STAR_");
            attrs.append(" | ✨ ").append(v);
        }

        // BONUS
        if (name.contains("WITH_BONUS")) attrs.append(" | bonus");
        if (name.contains("NO_BONUS")) attrs.append(" | no-bonus");

        // EXTRA P
        if (name.matches(".*_[0-9]+P.*")) {
            int v = extractPoints(name);
            attrs.append(" | +").append(v).append("⭐");
        }

        // INVENTOR
        if (name.startsWith("INVENTOR")) {
            attrs.append(" | tech: ").append(extractInvention(name));
        }

        // EVENT
        if (name.startsWith("EVENT")) {
            attrs.append(" | ").append(extractEventType(name));
        }

        return base + attrs;
    }

    // ================= BUILDINGS =================

    private static String buildBuilding(String name, String era) {

        String nome;
        String effetto;

        if (name.contains("IMMUNITY_SHAMANIC")) {
            nome = "Totem Protettivo";
            effetto = "rituale → immune";
        }
        else if (name.contains("EXTRA_FOOD_ONDRAW")) {
            nome = "Deposito Cibo";
            effetto = "presa → +🍖";
        }
        else if (name.contains("CHARACTER_SET_ONDRAW")) {
            nome = "Villaggio";
            effetto = "presa → bonus set";
        }
        else if (name.contains("COUPLE_INVENTORS_ONDRAW")) {
            nome = "Officina";
            effetto = "presa → bonus inventori";
        }
        else if (name.contains("ARTIST_COUNTER_STARVATION")) {
            nome = "Rifugio Artisti";
            effetto = "sost. → -🍖 artisti";
        }
        else if (name.contains("PICKER_COUNTER_STARVATION")) {
            nome = "Dispensa";
            effetto = "sost. → -🍖 raccogl.";
        }
        else if (name.contains("INVENTOR_COUNTER_STARVATION")) {
            nome = "Laboratorio";
            effetto = "sost. → -🍖 inventori";
        }
        else if (name.contains("HUNTING_EVENT")) {
            nome = "Terreni Caccia";
            effetto = "caccia → +🍖 +⭐";
        }
        else if (name.contains("CAVE_PAINTING_EVENT")) {
            nome = "Grotte Sacre";
            effetto = "pitture → bonus";
        }
        else if (name.contains("DOUBLE_SHAMANIC")) {
            nome = "Santuario";
            effetto = "rituale → bonus doppio";
        }
        else if (name.contains("EXTRA_SHAMAN_STAR")) {
            nome = "Altare";
            effetto = "rituale → +✨";
        }
        else if (name.contains("DOUBLE_BUILDER_ENDGAME")) {
            nome = "Grande Cantiere";
            effetto = "fine → bonus costruttori";
        }
        else if (name.contains("SET_CHARACTER_ENDGAME")) {
            nome = "Tribù Completa";
            effetto = "fine → bonus set";
        }
        else if (name.contains("PRESTIGE_ENDGAME")) {
            nome = "Monumento";
            effetto = "fine → +⭐";
        }
        else if (name.contains("INVENTOR_ENDGAME")) {
            nome = "Accademia";
            effetto = "fine → bonus inventori";
        }
        else if (name.contains("ARTIST_ENDGAME")) {
            nome = "Museo";
            effetto = "fine → bonus artisti";
        }
        else if (name.contains("PICKER_ENDGAME")) {
            nome = "Deposito";
            effetto = "fine → bonus raccogl.";
        }
        else if (name.contains("HUNTER_ENDGAME")) {
            nome = "Campo Caccia";
            effetto = "fine → bonus cacciatori";
        }
        else if (name.contains("BUILDER_ENDGAME")) {
            nome = "Città";
            effetto = "fine → bonus costruttori";
        }
        else if (name.contains("SHAMAN_ENDGAME")) {
            nome = "Tempio";
            effetto = "fine → bonus sciamani";
        }
        else if (name.contains("EXTRA_CARD_ONDRAW")) {
            nome = "Centro Strategico";
            effetto = "presa → +carta";
        }
        else {
            nome = "Edificio";
            effetto = "effetto";
        }

        return "🏠 " + nome + " " + era + " | " + effetto;
    }

    // ================= HELPERS =================

    private static String extractEra(String name) {
        if (name.contains("_E1_")) return "E1";
        if (name.contains("_E2_")) return "E2";
        if (name.contains("_E3_")) return "E3";
        return "";
    }

    private static String extractType(String name) {
        if (name.startsWith("BUILDER")) return "Builder";
        if (name.startsWith("SHAMAN")) return "Shaman";
        if (name.startsWith("HUNTER")) return "Hunter";
        if (name.startsWith("ARTIST")) return "Artist";
        if (name.startsWith("PICKER")) return "Picker";
        if (name.startsWith("INVENTOR")) return "Inventor";
        if (name.startsWith("EVENT")) return "Evento";
        return "";
    }

    private static String extractTypeIcon(String name) {
        if (name.startsWith("BUILDER")) return "👷";
        if (name.startsWith("SHAMAN")) return "🧙";
        if (name.startsWith("HUNTER")) return "🏹";
        if (name.startsWith("ARTIST")) return "🎨";
        if (name.startsWith("PICKER")) return "🧺";
        if (name.startsWith("INVENTOR")) return "⚙️";
        if (name.startsWith("EVENT")) return "⚡";
        return "";
    }

    private static int extractNumberAfter(String name, String key) {
        int i = name.indexOf(key);
        if (i == -1) return 0;

        i += key.length();
        StringBuilder num = new StringBuilder();

        while (i < name.length() && Character.isDigit(name.charAt(i))) {
            num.append(name.charAt(i++));
        }

        return num.length() == 0 ? 0 : Integer.parseInt(num.toString());
    }

    private static int extractPoints(String name) {
        String[] parts = name.split("_");
        for (String p : parts) {
            if (p.endsWith("P")) {
                return Integer.parseInt(p.replace("P", ""));
            }
        }
        return 0;
    }

    private static String extractInvention(String name) {
        String[] parts = name.split("_");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("INVENTOR") && i + 2 < parts.length) {
                return parts[i + 2];
            }
        }
        return "";
    }

    private static String extractEventType(String name) {
        if (name.contains("HUNTING")) return "caccia";
        if (name.contains("SHAMANIC_RITUAL")) return "rituale";
        if (name.contains("CAVE_PAINTING")) return "pitture";
        if (name.contains("STARVATION")) return "sostentamento";
        return "evento";
    }
}