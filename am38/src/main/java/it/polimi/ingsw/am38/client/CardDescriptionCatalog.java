package it.polimi.ingsw.am38.client;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.EnumMap;
import java.util.Map;

public final class CardDescriptionCatalog {

    private static final Map<CardId, String> DESCRIPTIONS = new EnumMap<>(CardId.class);

    static {

        // =======================================================
        // ======================= ERA 1 =========================
        // =======================================================

        // BUILDERS
        DESCRIPTIONS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0,
                "Builder (Era 1): -2 cibo → +0 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3,
                "Builder (Era 1): -1 cibo → +3 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2,
                "Builder (Era 1): -1 cibo → +2 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1,
                "Builder (Era 1): -2 cibo → +1 prestigio.");

        // SHAMANS
        DESCRIPTIONS.put(CardId.SHAMAN_E1_STAR_1,
                "Shaman (Era 1): Genera 1 stella.");
        DESCRIPTIONS.put(CardId.SHAMAN_E1_STAR_2,
                "Shaman (Era 1): Genera 2 stelle.");

        // HUNTERS
        DESCRIPTIONS.put(CardId.HUNTER_E1_NO_BONUS,
                "Hunter (Era 1): Cacciatore base.");
        DESCRIPTIONS.put(CardId.HUNTER_E1_WITH_BONUS,
                "Hunter (Era 1): Cacciatore con bonus.");

        // ALTRE CARTE
        DESCRIPTIONS.put(CardId.ARTIST_E1,
                "Artist (Era 1): Interagisce con eventi artistici.");
        DESCRIPTIONS.put(CardId.PICKER_E1,
                "Picker (Era 1): Raccoglie risorse.");

        // INVENTORS
        DESCRIPTIONS.put(CardId.INVENTOR_E1_NAVIGATION,
                "Inventor (Era 1): Sblocca Navigazione.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_BAKERY,
                "Inventor (Era 1): Sblocca Panificazione.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_LEATHERWORKING,
                "Inventor (Era 1): Sblocca Lavorazione Cuoio.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_WEAPONRY,
                "Inventor (Era 1): Sblocca Armi.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_KNOTTING,
                "Inventor (Era 1): Sblocca Intreccio.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_MUSIC,
                "Inventor (Era 1): Sblocca Musica.");
        DESCRIPTIONS.put(CardId.INVENTOR_E1_POTTERY,
                "Inventor (Era 1): Sblocca Ceramica.");

        // EVENTS
        DESCRIPTIONS.put(CardId.EVENT_E1_HUNTING,
                "Evento: Caccia → Guadagni cibo.");
        DESCRIPTIONS.put(CardId.EVENT_E1_SHAMANIC_RITUAL,
                "Evento: Rituale sciamanico → Guadagni/Penalità.");
        DESCRIPTIONS.put(CardId.EVENT_E1_CAVE_PAINTING,
                "Evento: Pittura rupestre → Bonus arte.");
        DESCRIPTIONS.put(CardId.EVENT_E1_STARVATION,
                "Evento: Carestia → Perdi cibo.");

        // BUILDINGS
        DESCRIPTIONS.put(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW,
                "Edificio: Immunità agli eventi sciamanici.");
        DESCRIPTIONS.put(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW,
                "Edificio: Cibo extra quando peschi.");
        DESCRIPTIONS.put(CardId.BUILDING_E1_CHARACTER_SET_ONDRAW,
                "Edificio: Bonus set personaggi.");
        DESCRIPTIONS.put(CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW,
                "Edificio: Bonus coppia inventori.");
        DESCRIPTIONS.put(CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION,
                "Edificio: Artist protegge dalla carestia.");
        DESCRIPTIONS.put(CardId.BUILDING_E1_PICKER_COUNTER_STARVATION,
                "Edificio: Picker protegge dalla carestia.");

        // =======================================================
        // ======================= ERA 2 =========================
        // =======================================================

        // BUILDERS
        DESCRIPTIONS.put(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3,
                "Builder (Era 2): -2 cibo → +3 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1,
                "Builder (Era 2): -2 cibo → +1 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4,
                "Builder (Era 2): -1 cibo → +4 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2,
                "Builder (Era 2): -1 cibo → +2 prestigio.");

        // SHAMANS
        DESCRIPTIONS.put(CardId.SHAMAN_E2_STAR_1,
                "Shaman (Era 2): Genera 1 stella.");
        DESCRIPTIONS.put(CardId.SHAMAN_E2_STAR_2,
                "Shaman (Era 2): Genera 2 stelle.");

        // HUNTERS
        DESCRIPTIONS.put(CardId.HUNTER_E2_NO_BONUS,
                "Hunter (Era 2): Base.");
        DESCRIPTIONS.put(CardId.HUNTER_E2_WITH_BONUS,
                "Hunter (Era 2): Con bonus.");

        DESCRIPTIONS.put(CardId.ARTIST_E2,
                "Artist (Era 2): Bonus artistici avanzati.");
        DESCRIPTIONS.put(CardId.PICKER_E2,
                "Picker (Era 2): Raccolta migliorata.");

        // EVENTS
        DESCRIPTIONS.put(CardId.EVENT_E2_HUNTING,
                "Evento: Caccia avanzata.");
        DESCRIPTIONS.put(CardId.EVENT_E2_SHAMANIC_RITUAL,
                "Evento: Rituale potente.");
        DESCRIPTIONS.put(CardId.EVENT_E2_CAVE_PAINTING,
                "Evento: Arte avanzata.");
        DESCRIPTIONS.put(CardId.EVENT_E2_STARVATION,
                "Evento: Grave carestia.");

        // BUILDINGS
        DESCRIPTIONS.put(CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME,
                "Edificio: Raddoppia i Builder a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_SET_CHARACTER_ENDGAME,
                "Edificio: Bonus set personaggi a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW,
                "Edificio: Raddoppia effetti sciamanici.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW,
                "Edificio: Stelle extra dagli Shaman.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION,
                "Edificio: Inventor protegge da carestia.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_HUNTING_EVENT,
                "Edificio: Potenzia la caccia.");
        DESCRIPTIONS.put(CardId.BUILDING_E2_CAVE_PAINTING_EVENT,
                "Edificio: Potenzia arte.");

        // =======================================================
        // ======================= ERA 3 =========================
        // =======================================================

        // BUILDERS
        DESCRIPTIONS.put(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5,
                "Builder (Era 3): -1 cibo → +5 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3,
                "Builder (Era 3): -2 cibo → +3 prestigio.");
        DESCRIPTIONS.put(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2,
                "Builder (Era 3): -2 cibo → +2 prestigio.");

        // SHAMANS
        DESCRIPTIONS.put(CardId.SHAMAN_E3_STAR_2,
                "Shaman (Era 3): 2 stelle.");
        DESCRIPTIONS.put(CardId.SHAMAN_E3_STAR_3,
                "Shaman (Era 3): 3 stelle.");

        // HUNTERS
        DESCRIPTIONS.put(CardId.HUNTER_E3_NO_BONUS,
                "Hunter (Era 3): Base.");
        DESCRIPTIONS.put(CardId.HUNTER_E3_WITH_BONUS,
                "Hunter (Era 3): Potenziato.");

        DESCRIPTIONS.put(CardId.ARTIST_E3,
                "Artist (Era 3): Massimo livello artistico.");
        DESCRIPTIONS.put(CardId.PICKER_E3,
                "Picker (Era 3): Raccolta ottimale.");

        // EVENTS
        DESCRIPTIONS.put(CardId.EVENT_E3_HUNTING,
                "Evento: Grande caccia.");
        DESCRIPTIONS.put(CardId.EVENT_E3_SHAMANIC_RITUAL,
                "Evento: Rituale supremo.");
        DESCRIPTIONS.put(CardId.EVENT_E3_CAVE_PAINTING,
                "Evento: Arte avanzata.");
        DESCRIPTIONS.put(CardId.EVENT_E3_STARVATION,
                "Evento: Carestia devastante.");

        // BUILDINGS
        DESCRIPTIONS.put(CardId.BUILDING_E3_PRESTIGE_ENDGAME,
                "Edificio: Prestigio extra a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_INVENTOR_ENDGAME,
                "Edificio: Bonus inventori a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_ARTIST_ENDGAME,
                "Edificio: Bonus artisti a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_PICKER_ENDGAME,
                "Edificio: Bonus picker a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_HUNTER_ENDGAME,
                "Edificio: Bonus hunter a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_BUILDER_ENDGAME,
                "Edificio: Bonus builder a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_SHAMAN_ENDGAME,
                "Edificio: Bonus shaman a fine partita.");
        DESCRIPTIONS.put(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW,
                "Edificio: Carta extra quando peschi.");
    }

    private CardDescriptionCatalog() {}

    public static String getDescription(CardId id) {
        return DESCRIPTIONS.getOrDefault(id, "Descrizione non disponibile.");
    }
}
