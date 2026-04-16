package it.polimi.ingsw.am38.card;

import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.*;
import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.events.*;

import java.util.EnumMap;
import java.util.Map;

public final class CardCatalog {

    private static final Map<CardId, Card> CARDS = new EnumMap<>(CardId.class);

    static {

        // ===== ERA 1 – CHARACTERS =====
        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_0,
                new Builder( 1,
                        new FoodPoint(-2), new PrestigePoint(0)));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_3,
                new Builder( 1,
                        new FoodPoint(-1), new PrestigePoint(3)));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2,
                new Builder(CardId.BUILDER_E1_FOOD_MINUS_1_PRESTIGE_2, 1,
                        new FoodPoint(-1), new PrestigePoint(2)));

        CARDS.put(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1,
                new Builder(CardId.BUILDER_E1_FOOD_MINUS_2_PRESTIGE_1, 1,
                        new FoodPoint(-2), new PrestigePoint(1)));

        CARDS.put(CardId.SHAMAN_E1_STAR_1, new Shaman(CardId.SHAMAN_E1_STAR_1, 1, 1));
        CARDS.put(CardId.SHAMAN_E1_STAR_2, new Shaman(CardId.SHAMAN_E1_STAR_2, 1, 2));

        CARDS.put(CardId.HUNTER_E1_NO_BONUS, new Hunter(CardId.HUNTER_E1_NO_BONUS, 1, false));
        CARDS.put(CardId.HUNTER_E1_WITH_BONUS, new Hunter(CardId.HUNTER_E1_WITH_BONUS, 1, true));

        CARDS.put(CardId.ARTIST_E1, new Artist(CardId.ARTIST_E1, 1));
        CARDS.put(CardId.PICKER_E1, new Picker(CardId.PICKER_E1, 1));

        CARDS.put(CardId.INVENTOR_E1_NAVIGATION, new Inventor(CardId.INVENTOR_E1_NAVIGATION, 1, Invention.NAVIGATION));
        CARDS.put(CardId.INVENTOR_E1_BAKERY, new Inventor(CardId.INVENTOR_E1_BAKERY, 1, Invention.BAKERY));
        CARDS.put(CardId.INVENTOR_E1_LEATHERWORKING, new Inventor(CardId.INVENTOR_E1_LEATHERWORKING, 1, Invention.LEATHERWORKING));
        CARDS.put(CardId.INVENTOR_E1_WEAPONRY, new Inventor(CardId.INVENTOR_E1_WEAPONRY, 1, Invention.WEAPONRY));
        CARDS.put(CardId.INVENTOR_E1_KNOTTING, new Inventor(CardId.INVENTOR_E1_KNOTTING, 1, Invention.KNOTTING));
        CARDS.put(CardId.INVENTOR_E1_MUSIC, new Inventor(CardId.INVENTOR_E1_MUSIC, 1, Invention.MUSIC));
        CARDS.put(CardId.INVENTOR_E1_POTTERY, new Inventor(CardId.INVENTOR_E1_POTTERY, 1, Invention.POTTERY));

        // ===== ERA 1 – EVENTS =====
        CARDS.put(CardId.EVENT_E1_HUNTING, new Hunting(CardId.EVENT_E1_HUNTING, 1, 1, 1));
        CARDS.put(CardId.EVENT_E1_SHAMANIC_RITUAL, new ShamanicRitual(CardId.EVENT_E1_SHAMANIC_RITUAL, 1, 5, -3));
        CARDS.put(CardId.EVENT_E1_CAVE_PAINTING, new CavePainting(CardId.EVENT_E1_CAVE_PAINTING, 1, 1, -2, 0, 1));
        CARDS.put(CardId.EVENT_E1_STARVATION, new Starvation(CardId.EVENT_E1_STARVATION, 1, -1));

        // ===== BUILDINGS E1 =====
        CARDS.put(CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW,
                new BuildingOnDrawEffect(
                        CardId.BUILDING_E1_IMMUNITY_SHAMANIC_ONDRAW,
                        1, new PrestigePoint(2),
                        BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW,
                        new FoodPoint(2)
                ));

        CARDS.put(CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW,
                new BuildingOnDrawEffect(
                        CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW,
                        1, new PrestigePoint(3),
                        BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW,
                        new FoodPoint(3)
                ));

        // 👉 Continua ESATTAMENTE allo stesso modo per E2 ed E3
        // (lo schema è identico, cambia solo l’era e i parametri)
    }

    private CardCatalog() {}

    public static Card get(CardId id) {
        return CARDS.get(id);
    }
}

