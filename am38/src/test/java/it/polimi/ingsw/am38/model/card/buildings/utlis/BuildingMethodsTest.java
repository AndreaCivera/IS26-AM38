package it.polimi.ingsw.am38.model.card.buildings.utlis;

import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingMethodsTest {

    private PlayerHand player;

    @BeforeEach
    void setUp() {
        player = new PlayerHand(new Totem("TEST", ColorType.WHITE));
    }

    // =========================
    // ON DRAW
    // =========================

    @Test
    void extraShamanStarEffect_shouldAdd3Stars() {
        player.getScoringTable().put(ModifierKey.SHAMANSTARS, 0);

        BuildingMethods.extraShamanStarEffect(player);

        assertEquals(3, player.getScoringTable().get(ModifierKey.SHAMANSTARS));
    }

    @Test
    void extraDrawCardEffect_shouldSetTrue() {
        BuildingMethods.extraDrawCardEffect(player);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRACARD));
    }

    @Test
    void shamannImmunityOnLossEffect_shouldSetTrue() {
        BuildingMethods.shamannImmunityOnLossEffect(player);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.SHAMANIMMUNITY));
    }

    @Test
    void shamannMultiplierOnWinEffect_shouldSetMultiplier() {
        BuildingMethods.shamannMultiplierOnWinEffect(player);

        assertEquals(2, player.getModifierTable().get(ModifierKey.SHAMANICRITUALMULTIPLIER));
    }

    // =========================
    // ON EVENT
    // =========================

    @Test
    void starvationDiscountEffect_shouldAddFoodBasedOnCharacters() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();

        BuildingMethods.starvationDiscountEffect(player, CharacterType.HUNTER);

        int finalFood = player.getScoringTable().getFoodPoints().getValue();

        assertEquals(initialFood + 2, finalFood);
    }

    @Test
    void cavePaintingBonusEffect_shouldAddFoodForArtists() {
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();

        BuildingMethods.cavePaintingBonusEffect(player);

        int finalFood = player.getScoringTable().getFoodPoints().getValue();

        assertEquals(initialFood + 1, finalFood);
    }

    @Test
    void huntingBonusEffect_shouldAddFoodAndPrestige() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        int initialFood = player.getScoringTable().getFoodPoints().getValue();
        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        BuildingMethods.huntingBonusEffect(player);

        assertEquals(initialFood + 2, player.getScoringTable().getFoodPoints().getValue());
        assertEquals(initialPrestige + 2, player.getScoringTable().getPrestigePoints().getValue());
    }

    // =========================
    // END TURN
    // =========================

    @Test
    void foodInventorBonusEffect_shouldSetFlag() {
        BuildingMethods.foodInventorBonusEffect(player);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.ISINVENTOR));
    }

    @Test
    void foodBonusForAllCharacterSetEffect_shouldSetFlag() {
        BuildingMethods.foodBonusForAllCharacterSetEffect(player);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.SETCHARACTERFLAG));
    }

    @Test
    void isDrawnExtraFoodEffect_shouldSetFlag() {
        BuildingMethods.isDrawnExtraFoodEffect(player);

        assertTrue((Boolean) player.getModifierTable().get(ModifierKey.EXTRAFOODONBIDDINGTRAIL));
    }

    // =========================
    // END GAME
    // =========================

    @Test
    void endGameCharacterBonusEffect_shouldAddPrestige() {
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);
        player.getScoringTable().incrementCharacters(CharacterType.HUNTER);

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        BuildingMethods.endGameCharacterBonusEffect(player, CharacterType.HUNTER, 3);

        assertEquals(initialPrestige + 6,
                player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void endGamePrestigePointBonusEffect_shouldAdd25Points() {
        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        BuildingMethods.endGamePrestigePointBonusEffect(player);

        assertEquals(initialPrestige + 25,
                player.getScoringTable().getPrestigePoints().getValue());
    }

    @Test
    void builderMultiplierPrestigePointEffect_shouldMultiply() {
        player.getModifierTable().put(ModifierKey.BUILDERDISCOUNT, 3);

        int initialPrestige = player.getScoringTable().getPrestigePoints().getValue();

        BuildingMethods.builderMultiplierPrestigePointEffect(player);

        assertEquals(initialPrestige + 6,
                player.getScoringTable().getPrestigePoints().getValue());
    }
}