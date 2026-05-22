package it.polimi.ingsw.am38.utilities;

import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.CardCatalog;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardCatalogTest {

    @Test
    void buildings_shouldMatchCorrectSubclass() {

        for (CardId id : CardId.values()) {

            Card card = CardCatalog.get(id);
            if (card == null) {
                continue;
            }

            if (!(card instanceof Building building)) {
                continue;
            }

            BuildingEffectName effect = getEffectName(building);

            switch (effect) {

                // ---------- ON DRAW ----------
                case IMMUNITY_SHAMANIC_EVENT_ONDRAW,
                     DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW,
                     EXTRA_SHAMAN_STAR_ONDRAW,
                     EXTRA_CARD_BONUS_ONDRAW,
                     EXTRA_FOOD_BONUS_ONDRAW,
                     CHARACTER_SET_BONUS_ONDRAW,
                     COUPLE_OF_INVENTORS_BONUS_ONDRAW ->
                        assertTrue(building instanceof BuildingOnDrawEffect,
                                "Wrong class for " + id);

                // ---------- END GAME ----------
                case PRESTIGE_POINT_ENDGAME,
                     HUNTER_POINT_ENDGAME,
                     PICKER_POINT_ENDGAME,
                     SHAMAN_POINT_ENDGAME,
                     ARTIST_POINT_ENDGAME,
                     INVENTOR_POINT_ENDGAME,
                     BUILDER_POINT_ENDGAME,
                     DOUBLE_BUILDER_POINT_ENDGAME,
                     SET_CHARACTER_POINT_ENDGAME ->
                        assertInstanceOf(BuildingOnEndGameEffect.class, building, "Wrong class for " + id);

                // ---------- EVENT ----------
                case HUNTING_EVENT -> assertInstanceOf(BuildingOnHunting.class, building, "Wrong class for " + id);

                case CAVE_PAINTING_EVENT ->
                        assertInstanceOf(BuildingOnCavePainting.class, building, "Wrong class for " + id);

                case ARTIST_COUNTER_STARVATION_EVENT,
                     PICKER_COUNTER_STARVATION_EVENT,
                     INVENTOR_COUNTER_STARVATION_EVENT ->
                        assertInstanceOf(BuildingOnStarvation.class, building, "Wrong class for " + id);
            }
        }
    }

    private BuildingEffectName getEffectName(Building building) {
        try {
            var field = Building.class.getDeclaredField("effectName");
            field.setAccessible(true);
            return (BuildingEffectName) field.get(building);
        } catch (Exception e) {
            fail("Errore accesso reflection: " + e.getMessage());
            return null;
        }
    }


    @Test
    void catalogCards_shouldHaveCorrectEra() {

        for (CardId id : CardId.values()) {

            Card card = CardCatalog.get(id);

            // skip carte non presenti nel catalogo (es. TEST_UNIT)
            if (card == null) {
                continue;
            }

            int expectedEra = CardId.getEra(id);
            int actualEra = card.getEra();

            assertEquals(expectedEra, actualEra,
                    "Errore ERA per " + id +
                            " → expected: " + expectedEra +
                            ", actual: " + actualEra);
        }
    }


    private int extractEraFromId(CardId id) {
        String name = id.name();

        if (name.contains("_E1_")) return 1;
        if (name.contains("_E2_")) return 2;
        if (name.contains("_E3_")) return 3;

        fail("Impossibile determinare era da: " + name);
        return -1;
    }
}

