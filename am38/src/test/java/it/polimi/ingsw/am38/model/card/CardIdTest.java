package it.polimi.ingsw.am38.model.card;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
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

            Integer stars = CardId.getShamannStars(id);

            assertNotNull(stars);
            assertTrue(stars > 0, "Stars non validi per " + id);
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
    void event_shouldGenerateDescription() {
        for (CardId id : CardId.values()) {

            if (!CardId.isEvent(id)) continue;

            String desc = CardId.buildEventDescription(id);

            assertNotNull(desc);
            assertFalse(desc.isEmpty());

            assertTrue(desc.contains("⚡"),
                    "Descrizione non valida per " + id);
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
                    CardId.getShamannStars(id);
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