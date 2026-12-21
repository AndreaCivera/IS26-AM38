package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnHunting;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnStarvation;
import it.polimi.ingsw.am38.model.card.characters.*;
import it.polimi.ingsw.am38.model.card.events.CavePainting;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.card.events.ShamanicRitual;
import it.polimi.ingsw.am38.model.card.events.Starvation;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.util.EnumMap;
import java.util.Map;

/**
 * Catalog containing all card instances available in the game.
 * <p>
 * Cards are stored in a static map and indexed by their {@link CardId}.
 * This class provides centralized access to predefined character, event,
 * and building cards.
 * </p>
 */
public final class CardCatalog {

    /**
     * Map containing all cards indexed by their unique card identifier.
     */
    private static final Map<CardId, Card> CARDS = new EnumMap<>(CardId.class);

    static {

        // =======================================================
        // ======================= ERA 1 =========================
        // =======================================================

        // ================= BUILDERS =================
        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0,
                new Builder(1, new FoodPoint(-2), new PrestigePoint(0),
                        CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3,
                new Builder(1, new FoodPoint(-1), new PrestigePoint(3),
                        CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2,
                new Builder(1, new FoodPoint(-1), new PrestigePoint(2),
                        CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1_5P,
                new Builder(1, new FoodPoint(-2), new PrestigePoint(1),
                        CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1_5P));


        // ================= SHAMANS =================
        CARDS.put(CardId.SHAMAN_E1_STAR_1,
                new Shaman(1, 1, CardId.SHAMAN_E1_STAR_1));

        CARDS.put(CardId.SHAMAN_E1_STAR_2,
                new Shaman(1, 2, CardId.SHAMAN_E1_STAR_2));

        CARDS.put(CardId.SHAMAN_E1_STAR_1_4P,
                new Shaman(1, 1,CardId.SHAMAN_E1_STAR_1_4P));

        CARDS.put(CardId.SHAMAN_E1_STAR_2_5P,
                new Shaman(1, 2, CardId.SHAMAN_E1_STAR_2_5P));


        // ================= HUNTERS =================
        CARDS.put(CardId.HUNTER_E1_NO_BONUS_MAN,
                new Hunter(1, false, CardId.HUNTER_E1_NO_BONUS_MAN));

        CARDS.put(CardId.HUNTER_E1_WITH_BONUS_MAN,
                new Hunter(1, true, CardId.HUNTER_E1_WITH_BONUS_MAN));
        CARDS.put(CardId.HUNTER_E1_WITH_BONUS_BOY,
                new Hunter(1, true, CardId.HUNTER_E1_WITH_BONUS_BOY));
        CARDS.put(CardId.HUNTER_E1_NO_BONUS_MAN_3P,
                new Hunter(1, false, CardId.HUNTER_E1_NO_BONUS_MAN_3P));
        CARDS.put(CardId.HUNTER_E1_NO_BONUS_BOY_3P,
                new Hunter(1, false, CardId.HUNTER_E1_NO_BONUS_BOY_3P));


        // ================= ARTIST =================
        CARDS.put(CardId.ARTIST_E1_WOMAN_A,
                new Artist(1, CardId.ARTIST_E1_WOMAN_A));
        CARDS.put(CardId.ARTIST_E1_WOMAN_B,
                new Artist(1, CardId.ARTIST_E1_WOMAN_B));
        CARDS.put(CardId.ARTIST_E1_MAN,
                new Artist(1, CardId.ARTIST_E1_MAN));
        CARDS.put(CardId.ARTIST_E1_MAN_3P,
                new Artist(1, CardId.ARTIST_E1_MAN_3P));
        CARDS.put(CardId.ARTIST_E1_WOMAN_4P,
                new Artist(1, CardId.ARTIST_E1_WOMAN_4P));

        // ================= PICKER =================
        CARDS.put(CardId.PICKER_E1_WOMAN,
                new Picker(1, CardId.PICKER_E1_WOMAN));
        CARDS.put(CardId.PICKER_E1_MAN,
                new Picker(1, CardId.PICKER_E1_MAN));
        CARDS.put(CardId.PICKER_E1_WOMAN_3P,
                new Picker(1, CardId.PICKER_E1_WOMAN_3P));
        CARDS.put(CardId.PICKER_E1_MAN_5P,
                new Picker(1, CardId.PICKER_E1_MAN_5P));

        // ================= INVENTORS =================
        CARDS.put(CardId.INVENTOR_E1_NAVIGATION,
                new Inventor(1, Invention.NAVIGATION, CardId.INVENTOR_E1_NAVIGATION));

        CARDS.put(CardId.INVENTOR_E1_BAKERY,
                new Inventor(1, Invention.BAKERY, CardId.INVENTOR_E1_BAKERY));

        CARDS.put(CardId.INVENTOR_E1_LEATHERWORKING,
                new Inventor(1, Invention.LEATHERWORKING, CardId.INVENTOR_E1_LEATHERWORKING));

        CARDS.put(CardId.INVENTOR_E1_WEAPONRY,
                new Inventor(1, Invention.WEAPONRY, CardId.INVENTOR_E1_WEAPONRY));

        CARDS.put(CardId.INVENTOR_E1_KNOTTING_4P,
                new Inventor(1, Invention.KNOTTING, CardId.INVENTOR_E1_KNOTTING_4P));

        CARDS.put(CardId.INVENTOR_E1_MUSIC_4P,
                new Inventor(1, Invention.MUSIC, CardId.INVENTOR_E1_MUSIC_4P));

        CARDS.put(CardId.INVENTOR_E1_POTTERY_4P,
                new Inventor(1, Invention.POTTERY, CardId.INVENTOR_E1_POTTERY_4P));


        // ================= EVENTS =================
        CARDS.put(CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1,
                new Hunting(1, 1, 1, CardId.EVENT_E1_HUNTING_FOOD_1_PRESTIGE_1));

        CARDS.put(CardId.EVENT_E1_SHAMANIC_RITUAL_BONUS_5_MALUS_3,
                new ShamanicRitual(1, 5, -3, CardId.EVENT_E1_SHAMANIC_RITUAL_BONUS_5_MALUS_3));

        CARDS.put(CardId.EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1,
                new CavePainting(1, 1, -2, 0, 1, CardId.EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1));

        CARDS.put(CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1,
                new Starvation(1, -1, CardId.EVENT_E1_STARVATION_FOOD_1_PRESTIGE_1));


        // ================= BUILDINGS =================
        CARDS.put(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW_COST_5_PRESTIGE_2,
                new BuildingOnDrawEffect(1,
                        new PrestigePoint(2),
                        BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW,
                        new FoodPoint(5),
                        CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW_COST_5_PRESTIGE_2));

        CARDS.put(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3,
                new BuildingOnDrawEffect(1,
                        new PrestigePoint(3),
                        BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW,
                        new FoodPoint(3),
                        CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3));

        CARDS.put(CardId.BUILDING_E1_CHARACTER_SET_ONDRAW_COST_4_PRESTIGE_3,
                new BuildingOnDrawEffect(1,
                        new PrestigePoint(3),
                        BuildingEffectName.CHARACTER_SET_BONUS_ONDRAW,
                        new FoodPoint(4),
                        CardId.BUILDING_E1_CHARACTER_SET_ONDRAW_COST_4_PRESTIGE_3));

        CARDS.put(CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4,
                new BuildingOnDrawEffect(1,
                        new PrestigePoint(4),
                        BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW,
                        new FoodPoint(3),
                        CardId.BUILDING_E1_COUPLE_INVENTORS_ONDRAW_COST_3_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3,
                new BuildingOnStarvation(1,
                        new PrestigePoint(3),
                        BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT,
                        new FoodPoint(5),
                        CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3));

        CARDS.put(CardId.BUILDING_E1_PICKER_COUNTER_STARVATION_COST_4_PRESTIGE_4,
                new BuildingOnStarvation(1,
                        new PrestigePoint(4),
                        BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT,
                        new FoodPoint(4),
                        CardId.BUILDING_E1_PICKER_COUNTER_STARVATION_COST_4_PRESTIGE_4));
        // =======================================================
        // ======================= ERA 2 =========================
        // =======================================================

    // -------- BUILDERS --------
        CARDS.put(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3,
                new Builder(2, new FoodPoint(-2), new PrestigePoint(3),
                        CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_3));

        CARDS.put(CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1,
                new Builder(2, new FoodPoint(-2), new PrestigePoint(1),
                        CardId.BUILDER_E2_FOOD_MINUS_2_PRESTIGE_1));

        CARDS.put(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4,
                new Builder(2, new FoodPoint(-1), new PrestigePoint(4),
                        CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4));

        CARDS.put(CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2_3P,
                new Builder(2, new FoodPoint(-1), new PrestigePoint(2),
                        CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_2_3P));


        // -------- SHAMANS --------
        CARDS.put(CardId.SHAMAN_E2_STAR_1_5P,
                new Shaman(2, 1, CardId.SHAMAN_E2_STAR_1_5P));

        CARDS.put(CardId.SHAMAN_E2_STAR_2_A,
                new Shaman(2, 2, CardId.SHAMAN_E2_STAR_2_A));

        CARDS.put(CardId.SHAMAN_E2_STAR_2_B,
                new Shaman(2, 2, CardId.SHAMAN_E2_STAR_2_B));

        CARDS.put(CardId.SHAMAN_E2_STAR_2_5P,
                new Shaman(2, 2, CardId.SHAMAN_E2_STAR_2_5P));

        // -------- HUNTERS --------
        CARDS.put(CardId.HUNTER_E2_NO_BONUS_BOY,
                new Hunter(2, false, CardId.HUNTER_E2_NO_BONUS_BOY));

        CARDS.put(CardId.HUNTER_E2_NO_BONUS_MAN,
                new Hunter(2, false, CardId.HUNTER_E2_NO_BONUS_MAN));

        CARDS.put(CardId.HUNTER_E2_WITH_BONUS_BOY_3P,
                new Hunter(2, true, CardId.HUNTER_E2_WITH_BONUS_BOY_3P));

        CARDS.put(CardId.HUNTER_E2_WITH_BONUS_MAN,
                new Hunter(2, true, CardId.HUNTER_E2_WITH_BONUS_MAN));

        CARDS.put(CardId.HUNTER_E2_WITH_BONUS_BOY_4P,
                new Hunter(2, true, CardId.HUNTER_E2_WITH_BONUS_BOY_4P));

        CARDS.put(CardId.HUNTER_E2_NO_BONUS_MAN_5P,
                new Hunter(2, false, CardId.HUNTER_E2_NO_BONUS_MAN_5P));


        // -------- ARTIST --------
        CARDS.put(CardId.ARTIST_E2_WOMAN,
                new Artist(2, CardId.ARTIST_E2_WOMAN));

        CARDS.put(CardId.ARTIST_E2_MAN_A,
                new Artist(2, CardId.ARTIST_E2_MAN_A));

        CARDS.put(CardId.ARTIST_E2_MAN_B,
                new Artist(2, CardId.ARTIST_E2_MAN_B));

        CARDS.put(CardId.ARTIST_E2_WOMAN_3P,
                new Artist(2, CardId.ARTIST_E2_WOMAN_3P));

        // -------- PICKER --------
        CARDS.put(CardId.PICKER_E2_WOMAN,
                new Picker(2, CardId.PICKER_E2_WOMAN));

        CARDS.put(CardId.PICKER_E2_MAN_3P,
                new Picker(2, CardId.PICKER_E2_MAN_3P));

        CARDS.put(CardId.PICKER_E2_WOMAN_4P,
                new Picker(2, CardId.PICKER_E2_WOMAN_4P));

        CARDS.put(CardId.PICKER_E2_MAN_5P,
                new Picker(2, CardId.PICKER_E2_MAN_5P));

        // -------- INVENTORS --------
        CARDS.put(CardId.INVENTOR_E2_TOYMAKING,
                new Inventor(2, Invention.TOYMAKING, CardId.INVENTOR_E2_TOYMAKING));

        CARDS.put(CardId.INVENTOR_E2_POTTERY,
                new Inventor(2, Invention.POTTERY, CardId.INVENTOR_E2_POTTERY));

        CARDS.put(CardId.INVENTOR_E2_LEATHERWORKING,
                new Inventor(2, Invention.LEATHERWORKING, CardId.INVENTOR_E2_LEATHERWORKING));

        CARDS.put(CardId.INVENTOR_E2_MUSIC,
                new Inventor(2, Invention.MUSIC, CardId.INVENTOR_E2_MUSIC));

        CARDS.put(CardId.INVENTOR_E2_KNOTTING,
                new Inventor(2, Invention.KNOTTING, CardId.INVENTOR_E2_KNOTTING));

        CARDS.put(CardId.INVENTOR_E2_FISHING_4P,
                new Inventor(2, Invention.FISHING, CardId.INVENTOR_E2_FISHING_4P));


        // -------- EVENTS --------
        CARDS.put(CardId.EVENT_E2_HUNTING_FOOD_1_PRESTIGE_2,
                new Hunting(2, 2, 1, CardId.EVENT_E2_HUNTING_FOOD_1_PRESTIGE_2));

        CARDS.put(CardId.EVENT_E2_SHAMANIC_RITUAL_BONUS_10_MALUS_5,
                new ShamanicRitual(2, 10, -5, CardId.EVENT_E2_SHAMANIC_RITUAL_BONUS_10_MALUS_5));

        CARDS.put(CardId.EVENT_E2_CAVE_PAINTING_ARTIST_1_MALUS_2_BONUS_2,
                new CavePainting(2, 2, -2, 1, 2, CardId.EVENT_E2_CAVE_PAINTING_ARTIST_1_MALUS_2_BONUS_2));

        CARDS.put(CardId.EVENT_E2_STARVATION_FOOD_1_PRESTIGE_2,
                new Starvation(2, -2, CardId.EVENT_E2_STARVATION_FOOD_1_PRESTIGE_2));


        // -------- BUILDINGS ERA 2 --------
        CARDS.put(CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4,
                new BuildingOnEndGameEffect(2,
                        new PrestigePoint(4),
                        BuildingEffectName.DOUBLE_BUILDER_POINT_ENDGAME,
                        new FoodPoint(6),
                        CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E2_SET_CHARACTER_ENDGAME_COST_5_PRESTIGE_6,
                new BuildingOnEndGameEffect(2,
                        new PrestigePoint(6),
                        BuildingEffectName.SET_CHARACTER_POINT_ENDGAME,
                        new FoodPoint(5),
                        CardId.BUILDING_E2_SET_CHARACTER_ENDGAME_COST_5_PRESTIGE_6));

        CARDS.put(CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW_COST_7,
                new BuildingOnDrawEffect(2,
                        new PrestigePoint(0),
                        BuildingEffectName.DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW,
                        new FoodPoint(7),
                        CardId.BUILDING_E2_DOUBLE_SHAMANIC_ONDRAW_COST_7));

        CARDS.put(CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4,
                new BuildingOnDrawEffect(2,
                        new PrestigePoint(4),
                        BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW,
                        new FoodPoint(6),
                        CardId.BUILDING_E2_EXTRA_SHAMAN_STAR_ONDRAW_COST_6_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4,
                new BuildingOnStarvation(2,
                        new PrestigePoint(4),
                        BuildingEffectName.INVENTOR_COUNTER_STARVATION_EVENT,
                        new FoodPoint(7),
                        CardId.BUILDING_E2_INVENTOR_COUNTER_STARVATION_COST_7_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2,
                new BuildingOnHunting(2,
                        new PrestigePoint(2),
                        BuildingEffectName.HUNTING_EVENT,
                        new FoodPoint(7),
                        CardId.BUILDING_E2_HUNTING_EVENT_COST_7_PRESTIGE_2));

        CARDS.put(CardId.BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6,
                new BuildingOnCavePainting(2,
                        new PrestigePoint(6),
                        BuildingEffectName.CAVE_PAINTING_EVENT,
                        new FoodPoint(5),
                        CardId.BUILDING_E2_CAVE_PAINTING_EVENT_COST_5_PRESTIGE_6));

    // =======================================================
    // ======================= ERA 3 =========================
    // =======================================================

    // -------- BUILDERS --------
        CARDS.put(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5,
                new Builder(3, new FoodPoint(-1), new PrestigePoint(5),
                        CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_5));

        CARDS.put(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3,
                new Builder(3, new FoodPoint(-2), new PrestigePoint(3),
                        CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_3));

        CARDS.put(CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2,
                new Builder(3, new FoodPoint(-2), new PrestigePoint(2),
                        CardId.BUILDER_E3_FOOD_MINUS_2_PRESTIGE_2));

        CARDS.put(CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_4_5P,
                new Builder(3, new FoodPoint(-1), new PrestigePoint(4),
                        CardId.BUILDER_E3_FOOD_MINUS_1_PRESTIGE_4_5P));

        // -------- SHAMANS --------
        CARDS.put(CardId.SHAMAN_E3_STAR_2_3P,
                new Shaman(3, 2, CardId.SHAMAN_E3_STAR_2_3P));

        CARDS.put(CardId.SHAMAN_E3_STAR_3_A,
                new Shaman(3, 3, CardId.SHAMAN_E3_STAR_3_A));

        CARDS.put(CardId.SHAMAN_E3_STAR_3_B,
                new Shaman(3, 3, CardId.SHAMAN_E3_STAR_3_B));

        CARDS.put(CardId.SHAMAN_E3_STAR_2,
                new Shaman(3, 2, CardId.SHAMAN_E3_STAR_2));

        CARDS.put(CardId.SHAMAN_E3_STAR_2_4P,
                new Shaman(3, 2, CardId.SHAMAN_E3_STAR_2_4P));



        // -------- HUNTERS --------
        CARDS.put(CardId.HUNTER_E3_WITH_BONUS_BOY_5P,
                new Hunter(3, true, CardId.HUNTER_E3_WITH_BONUS_BOY_5P));

        CARDS.put(CardId.HUNTER_E3_NO_BONUS_MAN,
                new Hunter(3, false, CardId.HUNTER_E3_NO_BONUS_MAN));

        CARDS.put(CardId.HUNTER_E3_NO_BONUS_BOY,
                new Hunter(3, false, CardId.HUNTER_E3_NO_BONUS_BOY));

        CARDS.put(CardId.HUNTER_E3_WITH_BONUS_MAN,
                new Hunter(3, true, CardId.HUNTER_E3_WITH_BONUS_MAN));

        // -------- ARTIST --------
        CARDS.put(CardId.ARTIST_E3_MAN_5P,
                new Artist(3, CardId.ARTIST_E3_MAN_5P));

        CARDS.put(CardId.ARTIST_E3_WOMAN_A,
                new Artist(3, CardId.ARTIST_E3_WOMAN_A));

        CARDS.put(CardId.ARTIST_E3_WOMAN_B,
                new Artist(3, CardId.ARTIST_E3_WOMAN_B));

        CARDS.put(CardId.ARTIST_E3_MAN,
                new Artist(3, CardId.ARTIST_E3_MAN));

        // -------- PICKER --------
        CARDS.put(CardId.PICKER_E3_WOMAN_5P,
                new Picker(3, CardId.PICKER_E3_WOMAN_5P));

        CARDS.put(CardId.PICKER_E3_MAN_4P,
                new Picker(3, CardId.PICKER_E3_MAN_4P));

        CARDS.put(CardId.PICKER_E3_WOMAN,
                new Picker(3, CardId.PICKER_E3_WOMAN));

        // -------- INVENTORS --------
        CARDS.put(CardId.INVENTOR_E3_TOYMAKING,
                new Inventor(3, Invention.TOYMAKING, CardId.INVENTOR_E3_TOYMAKING));

        CARDS.put(CardId.INVENTOR_E3_BAKERY,
                new Inventor(3, Invention.BAKERY, CardId.INVENTOR_E3_BAKERY));

        CARDS.put(CardId.INVENTOR_E3_FISHING,
                new Inventor(3, Invention.FISHING, CardId.INVENTOR_E3_FISHING));

        CARDS.put(CardId.INVENTOR_E3_JEWELLERY,
                new Inventor(3, Invention.JEWELLERY, CardId.INVENTOR_E3_JEWELLERY));

        CARDS.put(CardId.INVENTOR_E3_JEWELLERY_4P,
                new Inventor(3, Invention.JEWELLERY, CardId.INVENTOR_E3_JEWELLERY_4P));

        CARDS.put(CardId.INVENTOR_E3_NAVIGATION_3P,
                new Inventor(3, Invention.NAVIGATION, CardId.INVENTOR_E3_NAVIGATION_3P));

        CARDS.put(CardId.INVENTOR_E3_WEAPONRY_3P,
                new Inventor(3, Invention.WEAPONRY, CardId.INVENTOR_E3_WEAPONRY_3P));


        // -------- EVENTS --------
        CARDS.put(CardId.EVENT_E3_HUNTING_FOOD_1_PRESTIGE_3,
                new Hunting(3, 3, 1, CardId.EVENT_E3_HUNTING_FOOD_1_PRESTIGE_3));

        CARDS.put(CardId.EVENT_E3_SHAMANIC_RITUAL_FINAL_BONUS_15_MALUS_7,
                new ShamanicRitual(3, 15, -7, CardId.EVENT_E3_SHAMANIC_RITUAL_FINAL_BONUS_15_MALUS_7));

        CARDS.put(CardId.EVENT_E3_CAVE_PAINTING_ARTIST_2_MALUS_2_BONUS_3,
                new CavePainting(3, 3, -2, 2, 3, CardId.EVENT_E3_CAVE_PAINTING_ARTIST_2_MALUS_2_BONUS_3));

        CARDS.put(CardId.EVENT_E3_STARVATION_FINAL_FOOD_1_PRESTIGE_3,
                new Starvation(3, -3, CardId.EVENT_E3_STARVATION_FINAL_FOOD_1_PRESTIGE_3));


        // -------- BUILDINGS ERA 3 --------
        CARDS.put(CardId.BUILDING_E3_PRESTIGE_ENDGAME_COST_10,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(0),
                        BuildingEffectName.PRESTIGE_POINT_ENDGAME,
                        new FoodPoint(10),
                        CardId.BUILDING_E3_PRESTIGE_ENDGAME_COST_10));

        CARDS.put(CardId.BUILDING_E3_INVENTOR_ENDGAME_COST_6_PRESTIGE_6,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(6),
                        BuildingEffectName.INVENTOR_POINT_ENDGAME,
                        new FoodPoint(6),
                        CardId.BUILDING_E3_INVENTOR_ENDGAME_COST_6_PRESTIGE_6));

        CARDS.put(CardId.BUILDING_E3_ARTIST_ENDGAME_COST_7_PRESTIGE_4,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(4),
                        BuildingEffectName.ARTIST_POINT_ENDGAME,
                        new FoodPoint(7),
                        CardId.BUILDING_E3_ARTIST_ENDGAME_COST_7_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(6),
                        BuildingEffectName.PICKER_POINT_ENDGAME,
                        new FoodPoint(7),
                        CardId.BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6));

        CARDS.put(CardId.BUILDING_E3_HUNTER_ENDGAME_COST_8_PRESTIGE_8,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(8),
                        BuildingEffectName.HUNTER_POINT_ENDGAME,
                        new FoodPoint(8),
                        CardId.BUILDING_E3_HUNTER_ENDGAME_COST_8_PRESTIGE_8));

        CARDS.put(CardId.BUILDING_E3_BUILDER_ENDGAME_COST_6_PRESTIGE_3,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(3),
                        BuildingEffectName.BUILDER_POINT_ENDGAME,
                        new FoodPoint(6),
                        CardId.BUILDING_E3_BUILDER_ENDGAME_COST_6_PRESTIGE_3));

        CARDS.put(CardId.BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4,
                new BuildingOnEndGameEffect(3,
                        new PrestigePoint(4),
                        BuildingEffectName.SHAMAN_POINT_ENDGAME,
                        new FoodPoint(7),
                        CardId.BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4));

        CARDS.put(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3,
                new BuildingOnDrawEffect(3,
                        new PrestigePoint(3),
                        BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW,
                        new FoodPoint(9),
                        CardId.BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3));
    }


    /**
     * Prevents instantiation of this utility class.
     */
    private CardCatalog() {}

    /**
     * Returns the card associated with the specified identifier.
     *
     * @param id the identifier of the card to retrieve
     * @return the card associated with the given identifier, or {@code null} if no card is registered
     */
    public static Card get(CardId id) {
        return CARDS.get(id);
    }
}

