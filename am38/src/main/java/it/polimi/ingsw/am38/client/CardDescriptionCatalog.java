package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.EnumMap;
import java.util.Map;

public final class CardDescriptionCatalog {

    private static final Map<CardId, String> DESCRIPTIONS = new EnumMap<>(CardId.class);

    static {

        for (CardId id : CardId.values()) {

            String name = id.name();

            if (name.equals("TEST_UNIT")) {
                DESCRIPTIONS.put(id, "Carta di test.");
                continue;
            }

            String era = extractEra(name);
            String type = extractType(name);

            String description = switch (type) {
                case "BUILDER" -> "Builder (" + era + "): converte cibo in prestigio.";
                case "SHAMAN" -> "Shaman (" + era + "): genera stelle.";
                case "HUNTER" -> "Hunter (" + era + "): raccoglie cibo (possibili bonus).";
                case "ARTIST" -> "Artist (" + era + "): fornisce prestigio e bonus artistici.";
                case "PICKER" -> "Picker (" + era + "): raccoglie risorse.";
                case "INVENTOR" -> "Inventor (" + era + "): sblocca tecnologie.";
                case "EVENT" -> buildEventDescription(name);
                case "BUILDING" -> buildBuildingDescription(name, era);
                default -> "Descrizione non disponibile.";
            };

            // piccoli miglioramenti automatici sui bonus
            if (name.contains("PLUS")) {
                description += " Bonus prestigio aggiuntivo.";
            }
            if (name.contains("5P")) {
                description += " Bonus +5 prestigio.";
            }

            DESCRIPTIONS.put(id, description);
        }
    }

    private CardDescriptionCatalog() {}

    public static String getDescription(CardId id) {
        return DESCRIPTIONS.getOrDefault(id, "Descrizione non disponibile.");
    }

    // ===================== HELPERS =====================

    private static String extractEra(String name) {
        if (name.contains("_E1_")) return "Era 1";
        if (name.contains("_E2_")) return "Era 2";
        if (name.contains("_E3_")) return "Era 3";
        return "";
    }

    private static String extractType(String name) {
        if (name.startsWith("BUILDER")) return "BUILDER";
        if (name.startsWith("SHAMAN")) return "SHAMAN";
        if (name.startsWith("HUNTER")) return "HUNTER";
        if (name.startsWith("ARTIST")) return "ARTIST";
        if (name.startsWith("PICKER")) return "PICKER";
        if (name.startsWith("INVENTOR")) return "INVENTOR";
        if (name.startsWith("EVENT")) return "EVENT";
        if (name.startsWith("BUILDING")) return "BUILDING";
        return "";
    }

    private static String buildEventDescription(String name) {
        if (name.contains("HUNTING")) return "Evento: caccia → ottieni cibo.";
        if (name.contains("SHAMANIC_RITUAL")) return "Evento: rituale sciamanico → effetti vari.";
        if (name.contains("CAVE_PAINTING")) return "Evento: pittura rupestre → bonus arte.";
        if (name.contains("STARVATION")) return "Evento: carestia → perdi risorse.";
        return "Evento.";
    }

    private static String buildBuildingDescription(String name, String era) {

        String base = "Edificio (" + era + "): ";

        if (name.contains("ENDGAME")) return base + "bonus a fine partita.";
        if (name.contains("ONDRAW")) return base + "effetto attivo quando peschi.";
        if (name.contains("STARVATION")) return base + "protegge dalla carestia.";
        if (name.contains("HUNTING")) return base + "potenzia la caccia.";
        if (name.contains("CAVE_PAINTING")) return base + "potenzia arte.";

        return base + "effetto speciale.";
    }
}