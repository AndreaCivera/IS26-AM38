package it.polimi.ingsw.am38.model.card.buildings.utlis;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffect;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.buildings.utlis.BuildingBuilder;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingBuilderTest {

    private BuildingBuilder builder;
    private PlayerHand player;

    @BeforeEach
    void setUp() {
        builder = new BuildingBuilder();
        player = new PlayerHand(new Totem("TEST", ColorType.WHITE));
    }

    // =========================
    // UTILITY
    // =========================

    private void apply(BuildingEffectName name) {
        BuildingEffect effect = builder.createEventEffect(name);
        assertNotNull(effect, "Effect NON trovato per: " + name);
        effect.applyEffect(player);
    }

    // =========================
    // END GAME
    // =========================

    @Test
    void artistEndGameEffect_shouldAddCorrectPrestige() {
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        apply(BuildingEffectName.ARTIST_POINT_ENDGAME);

        assertEquals(8, player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void hunterEndGameEffect_shouldAddCorrectPrestige() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        apply(BuildingEffectName.HUNTER_POINT_ENDGAME);

        assertEquals(3, player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void prestigeFlatBonus_shouldAdd25() {
        apply(BuildingEffectName.PRESTIGE_POINT_ENDGAME);

        assertEquals(25, player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void setCharacterBonus_shouldWork() {
        // Aggiungi 1 carattere per ogni tipo
        for (CharacterType type : CharacterType.values()) {
            player.getScoringTable().incrementCharacters(type);
        }

        apply(BuildingEffectName.SET_CHARACTER_POINT_ENDGAME);

        // min = 1 → 1 * 6 = 6
        assertEquals(6, player.getScoringTable().getPrestigePoints().getValue());
    }

    // =========================
    // ON DRAW
    // =========================

    @Test
    void extraCardEffect_shouldSetModifier() {
        apply(BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRACARD));
    }

    @Test
    void shamanMultiplier_shouldBe2() {
        apply(BuildingEffectName.DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW);

        assertEquals(2, player.getModifierTable().get(ModifierKey.SHAMANICRITUALMULTIPLIER));
    }

    @Test
    void extraShamanStars_shouldAdd3() {
        player.getScoringTable().put(ModifierKey.SHAMANSTARS, 0);

        apply(BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW);

        assertEquals(3, player.getScoringTable().get(ModifierKey.SHAMANSTARS));
    }

    // =========================
    // ON EVENT
    // =========================

    @Test
    void huntingEvent_shouldAddFoodAndPrestige() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        apply(BuildingEffectName.HUNTING_EVENT);

        assertEquals(1, player.getScoringTable().getFoodPoints().getValue());
        assertEquals(1, player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void cavePainting_shouldAddFood() {
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        apply(BuildingEffectName.CAVE_PAINTING_EVENT);

        assertEquals(1, player.getScoringTable().getFoodPoints().getValue());
    }

    @Test
    void starvationCounter_shouldAddFood() {
        player.getScoringTable().incrementCharacters(CharacterType.PICKER);
        player.getScoringTable().incrementCharacters(CharacterType.PICKER);

        apply(BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT);

        assertEquals(2, player.getScoringTable().getFoodPoints().getValue());
    }

    // =========================
    // ON END TURN
    // =========================

    @Test
    void inventorBonus_shouldSetFlag() {
        apply(BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.ISINVENTOR));
    }

    @Test
    void setCharacterFlag_shouldBeTrue() {
        apply(BuildingEffectName.CHARACTER_SET_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.SETCHARACTERFLAG));
    }

    @Test
    void extraFoodFlag_shouldBeTrue() {
        apply(BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRAFOODONBIDDINGTRAIL));
    }

    // =========================
    // SANITY CHECK
    // =========================

    @Test
    void allEffects_shouldBeMapped() {
        for (BuildingEffectName name : BuildingEffectName.values()) {
            assertNotNull(builder.createEventEffect(name),
                    "Manca mapping per: " + name);
        }
    }
}