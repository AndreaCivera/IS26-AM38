package it.polimi.ingsw.am38.model.board.deck;

import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.CardCatalog;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class DeckUtils {

    // ================= ERA 1 =================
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
        deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS_MAN));
        deck.add(CardCatalog.get(CardId.HUNTER_E1_WITH_BONUS_MAN));
        deck.add(CardCatalog.get(CardId.HUNTER_E1_WITH_BONUS_BOY));

        // Artists
        deck.add(CardCatalog.get(CardId.ARTIST_E1_WOMAN_A));
        deck.add(CardCatalog.get(CardId.ARTIST_E1_MAN));
        deck.add(CardCatalog.get(CardId.ARTIST_E1_WOMAN_B));

        // Pickers
        deck.add(CardCatalog.get(CardId.PICKER_E1_WOMAN));
        deck.add(CardCatalog.get(CardId.PICKER_E1_MAN));

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_NAVIGATION));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_BAKERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_LEATHERWORKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E1_WEAPONRY));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1));
        deck.add(CardCatalog.get(CardId.EVENT_E1_SHAMANIC_RITUAL_BONUS_5_MALUS_3));
        deck.add(CardCatalog.get(CardId.EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1));
        deck.add(CardCatalog.get(CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1));

        return deck;
    }

    public static List<Card> createFirstEraDeck(Integer players) {
        List<Card> deck = createBasicFirstEraDeck();

        if (players >= 3) {
            deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS_BOY_3P));
            deck.add(CardCatalog.get(CardId.HUNTER_E1_NO_BONUS_MAN_3P));
            deck.add(CardCatalog.get(CardId.ARTIST_E1_MAN_3P));
            deck.add(CardCatalog.get(CardId.PICKER_E1_WOMAN_3P));
        }

        if (players >= 4) {
            deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_1_4P));
            deck.add(CardCatalog.get(CardId.INVENTOR_E1_KNOTTING_4P));
            deck.add(CardCatalog.get(CardId.INVENTOR_E1_MUSIC_4P));
            deck.add(CardCatalog.get(CardId.INVENTOR_E1_POTTERY_4P));
            deck.add(CardCatalog.get(CardId.ARTIST_E1_WOMAN_4P));
        }

        if (players >= 5) {
            deck.add(CardCatalog.get(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1_5P));
            deck.add(CardCatalog.get(CardId.SHAMAN_E1_STAR_2_5P));
            deck.add(CardCatalog.get(CardId.PICKER_E1_MAN_5P));
        }
        return deck;
    }

    // ================= ERA 2 =================

    private static List<Card> createBasicSecondEraDeck() {
        List<Card> deck = new LinkedList<>();

        // Builders
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1));
        deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4));

        // Shamans
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2_A));
        deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2_B));

        // Hunters
        deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS_BOY));
        deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS_MAN));
        deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS_MAN));

        // Artists
        deck.add(CardCatalog.get(CardId.ARTIST_E2_WOMAN));
        deck.add(CardCatalog.get(CardId.ARTIST_E2_MAN_A));
        deck.add(CardCatalog.get(CardId.ARTIST_E2_MAN_B));

        // Pickers
        deck.add(CardCatalog.get(CardId.PICKER_E2_WOMAN));

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_TOYMAKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_POTTERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_LEATHERWORKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_MUSIC));
        deck.add(CardCatalog.get(CardId.INVENTOR_E2_KNOTTING));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E2_HUNTING_FOOD_1_PRESTIGE_2));
        deck.add(CardCatalog.get(CardId.EVENT_E2_SHAMANIC_RITUAL_BONUS_10_MALUS_5));
        deck.add(CardCatalog.get(CardId.EVENT_E2_CAVE_PAINTING_ARTIST_1_MALUS_2_BONUS_2));
        deck.add(CardCatalog.get(CardId.EVENT_E2_STARVATION_FOOD_1_PRESTIGE_2));

        return deck;
    }

    public static List<Card> createSecondEraDeck(Integer players) {
        List<Card> deck = createBasicSecondEraDeck();

        if (players >= 3) {
            deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS_BOY_3P));
            deck.add(CardCatalog.get(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2_3P));
            deck.add(CardCatalog.get(CardId.PICKER_E2_MAN_3P));
            deck.add(CardCatalog.get(CardId.ARTIST_E2_WOMAN_3P));
        }

        if (players >= 4) {
            deck.add(CardCatalog.get(CardId.INVENTOR_E2_FISHING_4P));
            deck.add(CardCatalog.get(CardId.HUNTER_E2_WITH_BONUS_BOY_4P));
            deck.add(CardCatalog.get(CardId.PICKER_E2_WOMAN_4P));
        }

        if (players >= 5) {
            deck.add(CardCatalog.get(CardId.HUNTER_E2_NO_BONUS_MAN_5P));
            deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_1_5P));
            deck.add(CardCatalog.get(CardId.SHAMAN_E2_STAR_2_5P));
            deck.add(CardCatalog.get(CardId.PICKER_E2_MAN_5P));
        }

        return deck;
    }

    // ================= ERA 3 =================

    private static List<Card> createBasicThirdEraDeck() {
        List<Card> deck = new LinkedList<>();

        // Builders
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5));
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2));

        // Shamans
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2));
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_3_A));
        deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_3_B));

        // Hunters
        deck.add(CardCatalog.get(CardId.HUNTER_E3_NO_BONUS_MAN));
        deck.add(CardCatalog.get(CardId.HUNTER_E3_NO_BONUS_BOY));
        deck.add(CardCatalog.get(CardId.HUNTER_E3_WITH_BONUS_MAN));

        // Artists
        deck.add(CardCatalog.get(CardId.ARTIST_E3_MAN));
        deck.add(CardCatalog.get(CardId.ARTIST_E3_WOMAN_A));
        deck.add(CardCatalog.get(CardId.ARTIST_E3_WOMAN_B));

        // Pickers
        deck.add(CardCatalog.get(CardId.PICKER_E3_WOMAN));

        // Inventors
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_TOYMAKING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_BAKERY));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_FISHING));
        deck.add(CardCatalog.get(CardId.INVENTOR_E3_JEWELLERY));

        // Events
        deck.add(CardCatalog.get(CardId.EVENT_E3_HUNTING_FOOD_1_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.EVENT_E3_SHAMANIC_RITUAL_FINAL_BONUS_15_MALUS_7));
        deck.add(CardCatalog.get(CardId.EVENT_E3_CAVE_PAINTING_ARTIST_2_MALUS_2_BONUS_3));
        deck.add(CardCatalog.get(CardId.EVENT_E3_STARVATION_FINAL_FOOD_1_PRESTIGE_3));

        return deck;
    }

    public static List<Card> createThirdEraDeck(Integer players) {
        List<Card> deck = createBasicThirdEraDeck();

        if (players >= 3) {
            deck.add(CardCatalog.get(CardId.INVENTOR_E3_NAVIGATION_3P));
            deck.add(CardCatalog.get(CardId.INVENTOR_E3_WEAPONRY_3P));
            deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2_3P));
        }

        if (players >= 4) {
            deck.add(CardCatalog.get(CardId.SHAMAN_E3_STAR_2_4P));
            deck.add(CardCatalog.get(CardId.PICKER_E3_MAN_4P));
            deck.add(CardCatalog.get(CardId.INVENTOR_E3_JEWELLERY_4P));
        }

        if (players >= 5) {
            deck.add(CardCatalog.get(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_4_5P));
            deck.add(CardCatalog.get(CardId.ARTIST_E3_MAN_5P));
            deck.add(CardCatalog.get(CardId.HUNTER_E3_WITH_BONUS_BOY_5P));
            deck.add(CardCatalog.get(CardId.PICKER_E3_WOMAN_5P));
        }

        return deck;
    }

    // ================= BUILDINGS =================

    public static List<Card> createFirstBuildingEraDeck(Integer players) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW_COST_5_PRESTIGE_2));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_CHARACTER_SET_ONDRAW_COST_4_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDING_E1_PICKER_COUNTER_STARVATION_COST_4_PRESTIGE_4));

        Collections.shuffle(deck);
        return deck.subList(0, players == 2 ? 1 : 2);
    }

    public static List<Card> createSecondBuildingEraDeck(Integer players) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_SET_CHARACTER_ENDGAME_COST_5_PRESTIGE_6));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW_COST_7));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2));
        deck.add(CardCatalog.get(CardId.BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6));

        Collections.shuffle(deck);
        return deck.subList(0, players >= 4 ? 3 : 2);
    }

    public static List<Card> createThirdBuildingEraDeck(Integer players) {
        List<Card> deck = new LinkedList<>();

        deck.add(CardCatalog.get(CardId.BUILDING_E3_PRESTIGE_ENDGAME_COST_10));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_INVENTOR_ENDGAME_COST_6_PRESTIGE_6));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_ARTIST_ENDGAME_COST_7_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_HUNTER_ENDGAME_COST_8_PRESTIGE_8));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_BUILDER_ENDGAME_COST_6_PRESTIGE_3));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4));
        deck.add(CardCatalog.get(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3));

        Collections.shuffle(deck);
        return deck.subList(0, switch (players) {
            case 2 -> 3;
            case 3, 4 -> 4;
            case 5 -> 5;
            default -> throw new IllegalArgumentException();
        });
    }
}