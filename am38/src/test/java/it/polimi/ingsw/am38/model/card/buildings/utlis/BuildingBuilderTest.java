package it.polimi.ingsw.am38.model.card.buildings.utlis;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffect;
import it.polimi.ingsw.am38.model.card.buildings.BuildingEffectName;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

class BuildingBuilderTest {

    private BuildingBuilder builder;
    private PlayerHand player;

    @BeforeEach
    void setUp() {
        builder = new BuildingBuilder();
        player = new PlayerHand(new Totem("TEST", ColorType.WHITE));
    }

    private void apply(BuildingEffectName name) {
        BuildingEffect effect = builder.createEventEffect(name);
        assertNotNull(effect, "Effect not mapped: " + name);
        effect.applyEffect(player);
    }

    // =========================
    // MAPPING
    // =========================

    @ParameterizedTest
    @EnumSource(BuildingEffectName.class)
    void everyBuildingEffectName_shouldBeMapped(BuildingEffectName name) {
        assertNotNull(builder.createEventEffect(name), "Missing mapping for: " + name);
    }

    // =========================
    // END GAME - CHARACTER BONUS
    // =========================

    static Stream<Arguments> endGameCharacterBonusEffects() {
        return Stream.of(
                arguments(BuildingEffectName.ARTIST_POINT_ENDGAME, CharacterType.ARTIST, 4),
                arguments(BuildingEffectName.PICKER_POINT_ENDGAME, CharacterType.PICKER, 4),
                arguments(BuildingEffectName.SHAMAN_POINT_ENDGAME, CharacterType.SHAMAN, 4),
                arguments(BuildingEffectName.INVENTOR_POINT_ENDGAME, CharacterType.INVENTOR, 2),
                arguments(BuildingEffectName.HUNTER_POINT_ENDGAME, CharacterType.HUNTER, 3),
                arguments(BuildingEffectName.BUILDER_POINT_ENDGAME, CharacterType.BUILDER, 4)
        );
    }

    @ParameterizedTest
    @MethodSource("endGameCharacterBonusEffects")
    void endGameCharacterBonusEffects_shouldAddCorrectPrestige(
            BuildingEffectName effectName,
            CharacterType characterType,
            int multiplier
    ) {
        player.getScoringTable().incrementCharacters(characterType);
        player.getScoringTable().incrementCharacters(characterType);

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(effectName);

        assertEquals(
                initialPrestige + (2 * multiplier),
                player.getScoringTable().getPrestigePoints().getValue()
        );
    }

    @Test
    void prestigePointEndGame_shouldAdd25PrestigePoints() {
        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(BuildingEffectName.PRESTIGE_POINT_ENDGAME);

        assertEquals(
                initialPrestige + 25,
                player.getScoringTable().getPrestigePoints().getValue()
        );
    }

    @Test
    void doubleBuilderPointEndGame_shouldAddDoubleBuilderDiscountAsPrestige() {
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, 4);

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(BuildingEffectName.DOUBLE_BUILDER_POINT_ENDGAME);

        assertEquals(
                initialPrestige + 8,
                player.getScoringTable().getPrestigePoints().getValue()
        );
    }

    @Test
    void setCharacterPointEndGame_shouldAddSixPrestigeForEachCompleteSet() {
        for (CharacterType type : CharacterType.createCharacterTypesList()) {
            player.getScoringTable().incrementCharacters(type);
            player.getScoringTable().incrementCharacters(type);
        }

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(BuildingEffectName.SET_CHARACTER_POINT_ENDGAME);

        assertEquals(
                initialPrestige + 12,
                player.getScoringTable().getPrestigePoints().getValue()
        );
    }

    @Test
    void setCharacterPointEndGame_shouldUseMinimumCharacterCount() {
        for (CharacterType type : CharacterType.createCharacterTypesList()) {
            player.getScoringTable().incrementCharacters(type);
        }

        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(BuildingEffectName.SET_CHARACTER_POINT_ENDGAME);

        assertEquals(
                initialPrestige + 6,
                player.getScoringTable().getPrestigePoints().getValue()
        );
    }

    // =========================
    // ON END TURN / ON DRAW FLAGS
    // =========================

    @Test
    void coupleOfInventorsBonusOnDraw_shouldSetInventorFlag() {
        apply(BuildingEffectName.COUPLE_OF_INVENTORS_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.ISINVENTOR));
    }

    @Test
    void characterSetBonusOnDraw_shouldSetCharacterSetFlag() {
        apply(BuildingEffectName.CHARACTER_SET_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.SETCHARACTERFLAG));
    }

    @Test
    void extraFoodBonusOnDraw_shouldSetExtraFoodFlag() {
        apply(BuildingEffectName.EXTRA_FOOD_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRAFOODONBIDDINGTRAIL));
    }

    @Test
    void immunityShamanicEventOnDraw_shouldSetShamanImmunityFlag() {
        apply(BuildingEffectName.IMMUNITY_SHAMANIC_EVENT_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.SHAMANIMMUNITY));
    }

    @Test
    void extraCardBonusOnDraw_shouldSetExtraCardFlag() {
        apply(BuildingEffectName.EXTRA_CARD_BONUS_ONDRAW);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRACARD));
    }

    @Test
    void doubleBonusShamanicEventOnDraw_shouldSetMultiplierToTwo() {
        apply(BuildingEffectName.DOUBLE_BONUS_SHAMANIC_EVENT_ONDRAW);

        assertEquals(2, player.getModifierTable().get(ModifierKey.SHAMANICRITUALMULTIPLIER));
    }

    @Test
    void extraShamanStarOnDraw_shouldAddThreeShamanStars() {
        player.getScoringTable().put(ModifierKey.SHAMANSTARS, 0);

        apply(BuildingEffectName.EXTRA_SHAMAN_STAR_ONDRAW);

        assertEquals(3, player.getScoringTable().get(ModifierKey.SHAMANSTARS));
    }

    // =========================
    // ON EVENT
    // =========================

    @Test
    void huntingEvent_shouldAddOneFoodAndOnePrestigeForEachHunter() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();
        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        apply(BuildingEffectName.HUNTING_EVENT);

        assertEquals(initialFood + 3, player.getScoringTable().getFoodPoints().getValue());
        assertEquals(initialPrestige + 3, player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void cavePaintingEvent_shouldAddOneFoodForEachArtist() {
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();

        apply(BuildingEffectName.CAVE_PAINTING_EVENT);

        assertEquals(initialFood + 2, player.getScoringTable().getFoodPoints().getValue());
    }

    static Stream<Arguments> starvationCounterEffects() {
        return Stream.of(
                arguments(BuildingEffectName.ARTIST_COUNTER_STARVATION_EVENT, CharacterType.ARTIST),
                arguments(BuildingEffectName.PICKER_COUNTER_STARVATION_EVENT, CharacterType.PICKER),
                arguments(BuildingEffectName.INVENTOR_COUNTER_STARVATION_EVENT, CharacterType.INVENTOR)
        );
    }

    @ParameterizedTest
    @MethodSource("starvationCounterEffects")
    void starvationCounterEffects_shouldAddFoodBasedOnSpecificCharacterType(
            BuildingEffectName effectName,
            CharacterType characterType
    ) {
        player.getScoringTable().incrementCharacters(characterType);
        player.getScoringTable().incrementCharacters(characterType);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();

        apply(effectName);

        assertEquals(initialFood + 2, player.getScoringTable().getFoodPoints().getValue());
    }
}