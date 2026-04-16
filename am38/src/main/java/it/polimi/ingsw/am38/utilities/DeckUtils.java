
package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.card.Card;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class DeckUtils {
    // =====================================================
    // =================== ERA 1 ===========================
    // =====================================================

    private static List<Card> createBasicFirstEraDeck() {
        List<Card> deck = new LinkedList<>();

        // Builders
        deck.add(CardCatalog.get(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0));
        deck.add(CardCatalog.get(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2));

        // Shamans
        deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_1));
        deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_2));

        // Hunters
        deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E1_WITH_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E1_WITH_BONUS));

        // Artist ×3
        for (int i = 0; i < 3; i++) {
            deck.add(CardCatalog.get(CardId.ARTIST_E1));
        }

        // Picker ×4
        for (int i = 0; i < 4; i++) {
            deck.add(CardCatalog.get(CardId.PICKER_E1));
        }

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_NAVIGATION));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_BAKERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_LEATHERWORKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_WEAPONRY));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E1_HUNTING));
        deck.add(CardCatalog.get(CardId.EVENT_E1_SHAMANIC_RITUAL));
        deck.add(CardCatalog.get(CardId.EVENT_E1_CAVE_PAINTING));
        deck.add(CardCatalog.get(CardId.EVENT_E1_STARVATION));

        return deck;
    }

    public static List<Card> createFirstEraDeck(Integer numOfPlayer) {
        List<Card> deck = createBasicFirstEraDeck();

        if (numOfPlayer.equals(2)) return deck;

        // + Hunters ×2
        deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS));

        // + Artist
        deck.add(CardCatalog.get(CardId.ARTIST_E1));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E1));

        if (numOfPlayer.equals(3)) return deck;

        // + Shaman
        deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_1));

        // + Artist
        deck.add(CardCatalog.get(CardId.ARTIST_E1));

        // + Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_KNOTTING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_MUSIC));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_POTTERY));

        if (numOfPlayer.equals(4)) return deck;

        // + Builder
        deck.add(CardCatalog.get(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1));

        // + Shaman
        deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_2));

        if (numOfPlayer.equals(5)) return deck;
        return null;
    }

    // =====================================================
    // =================== ERA 2 ===========================
    // =====================================================

    private static List<Card> createBasicSecondEraDeck() {
        List<Card> deck = new LinkedList<>();

        // Builders
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1));
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4));

        // Shamans ×2
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2));
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2));

        // Artist ×3
        for (int i = 0; i < 3; i++) {
            deck.add(CardCatalog.get(CardId.ARTIST_E2));
        }

        // Picker
        deck.add(CardCatalog.get(CardId.PICKER_E2));

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_TOYMAKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_POTTERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_LEATHERWORKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_MUSIC));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_KNOTTING));

        // Hunters
        deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E2_HUNTING));
        deck.add(CardCatalog.get(CardId.EVENT_E2_SHAMANIC_RITUAL));
        deck.add(CardCatalog.get(CardId.EVENT_E2_CAVE_PAINTING));
        deck.add(CardCatalog.get(CardId.EVENT_E2_STARVATION));

        return deck;
    }

    public static List<Card> createSecondEraDeck(Integer numOfPlayer) {
        List<Card> deck = createBasicSecondEraDeck();

        if (numOfPlayer.equals(2)) return deck;

        // + Hunter
        deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS));

        // + Artist
        deck.add(CardCatalog.get(CardId.ARTIST_E2));

        // + Builder
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E2));

        if (numOfPlayer.equals(3)) return deck;

        // + Inventor
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_FISHING));

        // + Hunter
        deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E2));

        if (numOfPlayer.equals(4)) return deck;

        // + Builder
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1));

        // + Shamans
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_1));
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2));

        // + Hunter
        deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E2));

        if (numOfPlayer.equals(5)) return deck;

        return null;
    }

    // =====================================================
    // =================== ERA 3 ===========================
    // =====================================================
    private static List<Card> createBasicThirdEraDeck() {
        List<Card> deck = new LinkedList<>();

        // Builders
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5));
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2));

        // Shamans
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2));
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_3));
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_3));

        // Hunters
        deck.add(CardCatalog.get(CardId.HUNTER_E3_NO_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E3_NO_BONUS));
        deck.add(CardCatalog.get(CardId.HUNTER_E3_WITH_BONUS));

        // Artist ×3
        for (int i = 0; i < 3; i++) {
            deck.add(CardCatalog.get(CardId.ARTIST_E3));
        }

        // Picker
        deck.add(CardCatalog.get(CardId.PICKER_E3));

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_TOYMAKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_BAKERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_FISHING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_JEWELLERY));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E3_HUNTING));
        deck.add(CardCatalog.get(CardId.EVENT_E3_SHAMANIC_RITUAL));
        deck.add(CardCatalog.get(CardId.EVENT_E3_CAVE_PAINTING));
        deck.add(CardCatalog.get(CardId.EVENT_E3_STARVATION));

        return deck;
    }

    public static List<Card> createThirdEraDeck(Integer numOfPlayer) {
        List<Card> deck = createBasicThirdEraDeck();

        if (numOfPlayer.equals(2)) return deck;

        // + Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_NAVIGATION));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_WEAPONRY));

        // + Shaman
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2));

        if (numOfPlayer.equals(3)) return deck;

        // + Shaman
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2));

        // + Inventor
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_JEWELLERY));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E3));

        if (numOfPlayer.equals(4)) return deck;

        // + Builder
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5));

        // + Hunter
        deck.add(CardCatalog.get(CardId.HUNTER_E3_WITH_BONUS));

        // + Artist
        deck.add(CardCatalog.get(CardId.ARTIST_E3));

        // + Picker
        deck.add(CardCatalog.get(CardId.PICKER_E3));

        if (numOfPlayer.equals(5)) return deck;

        return null;
    }
    // =====================================================
    // ================= BUILDINGS =========================
    // =====================================================

    public static List<Card> createFirstBuildingEraDeck(Integer numOfPlayer) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_CHARACTER_SET_ONDRAW));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_PICKER_COUNTER_STARVATION));

        int numOfCard;
        switch (numOfPlayer) {
            case 2: numOfCard = 1; break;
            case 3: numOfCard = 2; break;
            case 4: numOfCard = 2; break;
            case 5: numOfCard = 2; break;
            default: throw new IllegalArgumentException();
        }

        Collections.shuffle(deck);
        return deck.subList(0, numOfCard);
    }

    public static List<Card> createSecondBuildingEraDeck(Integer numOfPlayer) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_SET_CHARACTER_ENDGAME));

        deck.add(CardCatalog.get(CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW));

        deck.add(CardCatalog.get(CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_HUNTING_EVENT));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_CAVE_PAINTING_EVENT));

        int numOfCard;
        switch (numOfPlayer) {
            case 2:
                numOfCard = 2;
                break;
            case 3:
                numOfCard = 2;
                break;
            case 4:
                numOfCard = 3;
                break;
            case 5:
                numOfCard = 3;
                break;
            default:
                throw new IllegalArgumentException("Invalid number of players: " + numOfPlayer);
        }

        Collections.shuffle(deck);
        return deck.subList(0, numOfCard);
    }

    public static List<Card> createThirdBuildingEraDeck(Integer numOfPlayer) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E3_PRESTIGE_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_INVENTOR_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_ARTIST_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_PICKER_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_HUNTER_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_BUILDER_ENDGAME));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_SHAMAN_ENDGAME));

        deck.add(CardCatalog.get(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW));

        int numOfCard;
        switch (numOfPlayer) {
            case 2:
                numOfCard = 3;
                break;
            case 3:
                numOfCard = 4;
                break;
            case 4:
                numOfCard = 4;
                break;
            case 5:
                numOfCard = 5;
                break;
            default:
                throw new IllegalArgumentException("Invalid number of players: " + numOfPlayer);
        }

        Collections.shuffle(deck);
        return deck.subList(0, numOfCard);
    }
}
