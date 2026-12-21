package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardIdTest {
    @Test
    void cardClassification_shouldBeConsistent() {
        for (CardId id : CardId.values()) {

            if (id == CardId.TEST_UNIT) continue;

            boolean isChar = CardId.isCharacter(id);
            boolean isEvent = CardId.isEvent(id);
            boolean isBuilding = CardId.isBuilding(id);

            int count = (isChar ? 1 : 0) + (isEvent ? 1 : 0) + (isBuilding ? 1 : 0);

            assertEquals(1, count,
                    "CardId classificato in modo errato: " + id);
        }
    }

    @Test
    void characterType_shouldMatchName() {
        for (CardId id : CardId.values()) {

            if (!CardId.isCharacter(id)) continue;

            CharacterType type = CardId.getCharacterType(id);
            assertNotNull(type, "CharacterType nullo per " + id);

            assertTrue(id.name().startsWith(type.name()),
                    "Mismatch tipo per " + id);
        }
    }

    @Test
    void inventor_shouldReturnCorrectInvention() {
        for (CardId id : CardId.values()) {

            if (CardId.getCharacterType(id) != CharacterType.INVENTOR) continue;

            Invention invention = CardId.getInvention(id);

            assertNotNull(invention, "Invention nulla per " + id);

            assertTrue(id.name().contains(invention.name()),
                    "Invention mismatch per " + id);
        }
    }

    @Test
    void builder_shouldParseValuesCorrectly() {
        for (CardId id : CardId.values()) {

            if (CardId.getCharacterType(id) != CharacterType.BUILDER) continue;

            Integer discount = CardId.getBuildingDiscountPoint(id);
            Integer prestige = CardId.getBuilderPrestigePoint(id);

            assertNotNull(discount);
            assertNotNull(prestige);

            assertTrue(discount >= 0);
            assertTrue(prestige >= 0);
        }
    }


    @Test
    void shaman_shouldParseStars() {
        for (CardId id : CardId.values()) {

            if (CardId.getCharacterType(id) != CharacterType.SHAMAN) continue;

            Integer stars = CardId.getShamansStars(id);

            assertNotNull(stars);
            assertTrue(stars > 0, "Stars non validi per " + id);
        }
    }

    @Test
    void event_shouldGenerateDescription() {
        for (CardId id : CardId.values()) {
            if (!CardId.isEvent(id)) continue;

            String description = CardId.buildEventDescription(id);

            assertNotNull(description, "Descrizione nulla per " + id);
            assertFalse(description.isBlank(), "Descrizione vuota per " + id);

            if (id.name().contains("HUNTING")) {
                assertTrue(description.contains("Hunting"), "Descrizione non valida per " + id);
                assertTrue(description.contains("🍖"), "Descrizione non valida per " + id);
                assertTrue(description.contains("⭐"), "Descrizione non valida per " + id);
            }

            if (id.name().contains("SHAMANIC_RITUAL")) {
                assertTrue(description.contains("Ritual"), "Descrizione non valida per " + id);
                assertTrue(description.contains("⭐"), "Descrizione non valida per " + id);
            }

            if (id.name().contains("CAVE_PAINTING")) {
                assertTrue(description.contains("Painting"), "Descrizione non valida per " + id);
                assertTrue(description.contains("🎨"), "Descrizione non valida per " + id);
            }

            if (id.name().contains("STARVATION")) {
                assertTrue(description.contains("Starvation"), "Descrizione non valida per " + id);
                assertTrue(description.contains("🍖"), "Descrizione non valida per " + id);
                assertTrue(description.contains("⭐"), "Descrizione non valida per " + id);
            }
        }
    }


    @Test
    void hunter_shouldParseBonusFlag() {
        for (CardId id : CardId.values()) {

            if (CardId.getCharacterType(id) != CharacterType.HUNTER) continue;

            Boolean bonus = CardId.getHunterBonus(id);

            assertNotNull(bonus);

            assertEquals(id.name().contains("WITH"), bonus,
                    "Bonus mismatch per " + id);
        }
    }

    @Test
    void era_shouldBeValid() {
        for (CardId id : CardId.values()) {

            if (id == CardId.TEST_UNIT) continue;

            int era = CardId.getEra(id);

            assertTrue(era >= 1 && era <= 3,
                    "Era non valida per " + id);
        }
    }

    @Test
    void buildingCostMatchId_shouldBeValid() {
        for (CardId id : CardId.values()) {
            if (!CardId.isBuilding(id)) continue;
            Building card = (Building) CardCatalog.get(id);
            assertEquals(card.getRequiredFood().getValue(), CardId.getBuildingFoodCost(id), "Building non valida per " + id);
        }
    }

    @Test
    void characterType_shouldMatchIdPrefix() {
        for (CardId id : CardId.values()) {
            if (!CardId.isCharacter(id)) continue;

            CharacterType expected = null;
            String name = id.name();

            if (name.startsWith("BUILDER")) expected = CharacterType.BUILDER;
            else if (name.startsWith("SHAMAN")) expected = CharacterType.SHAMAN;
            else if (name.startsWith("HUNTER")) expected = CharacterType.HUNTER;
            else if (name.startsWith("ARTIST")) expected = CharacterType.ARTIST;
            else if (name.startsWith("PICKER")) expected = CharacterType.PICKER;
            else if (name.startsWith("INVENTOR")) expected = CharacterType.INVENTOR;

            assertEquals(expected, CardId.getCharacterType(id), "CharacterType non valido per " + id);
        }
    }


    @Test
    void inventorInvention_shouldMatchId() {
        for (CardId id : CardId.values()) {
            if (!CardId.isCharacter(id)) continue;

            if (CardId.getCharacterType(id) == CharacterType.INVENTOR) {
                String[] parts = id.name().split("_");
                Invention expected = Invention.valueOf(parts[2]);

                assertEquals(expected, CardId.getInvention(id), "Invention non valida per " + id);
            } else {
                assertNull(CardId.getInvention(id), "Invention dovrebbe essere null per " + id);
            }
        }
    }


    @Test
    void allCardIdMethods_shouldNotThrowUnexpected() {

        for (CardId id : CardId.values()) {

            if (id == CardId.TEST_UNIT) continue;

            assertDoesNotThrow(() -> {
                CardId.getEra(id);

                if (CardId.isCharacter(id)) {
                    CardId.getCharacterType(id);
                    CardId.getInvention(id);
                    CardId.getBuildingDiscountPoint(id);
                    CardId.getBuilderPrestigePoint(id);
                    CardId.getShamansStars(id);
                    CardId.getHunterBonus(id);
                }

                if (CardId.isBuilding(id)) {
                    CardId.getBuildingFoodCost(id);
                    CardId.getBuildingPrestige(id);
                }

                if (CardId.isEvent(id)) {
                    CardId.buildEventDescription(id);
                }
            }, "Errore su CardId: " + id);
        }
    }

}